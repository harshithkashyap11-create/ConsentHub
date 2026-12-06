package com.consenthub.integration.talentportal;

import com.consenthub.application.ApplicationRegistry;
import com.consenthub.consent.ConsentService;
import com.consenthub.integration.ClientCredentials;
import com.consenthub.security.IdentityResolver;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/talentportal")
@ConditionalOnProperty(name="consenthub.mode", havingValue="consumer")
class InternshipController {
    private final MongoTemplate applications;
    private final RestClient hub;
    private final RestClient provider;
    private final ClientCredentials credentials;

    InternshipController(MongoTemplate applications, @Value("${consenthub.hub-url}") String hubUrl,
                        @Value("${consenthub.provider-url}") String providerUrl, @Value("${consenthub.token-url}") String tokenUrl,
                        @Value("${consenthub.client-secret}") String clientSecret) {
        this.applications = applications;
        this.hub = ClientCredentials.client(hubUrl);
        this.provider = ClientCredentials.client(providerUrl);
        this.credentials = new ClientCredentials(tokenUrl, "talentportal", clientSecret);
    }

    record Request(Set<String> fields, int hours, int uses) {}
    record Verification(String grantId, String accessId, Set<String> fields) {}

    @GetMapping
    List<Document> applications(@AuthenticationPrincipal Jwt actor) {
        var owner = IdentityResolver.human(actor, "recruiter");
        return applications.find(Query.query(Criteria.where("recruiterId").is(owner)).limit(100), Document.class, "internship_applications");
    }

    @PostMapping("/requests")
    Document request(@AuthenticationPrincipal Jwt actor, @RequestBody Request request) {
        var owner = IdentityResolver.human(actor, "recruiter");
        if (!ConsentService.validFields(request.fields())) throw new IllegalArgumentException("Choose permitted fields");
        Document response;
        try {
            response = hub.post().uri("/api/v1/consent-requests").headers(headers -> headers.setBearerAuth(credentials.token()))
                .body(Map.of("subjectId", ApplicationRegistry.STUDENT, "providerId", "univault", "purpose", ApplicationRegistry.PURPOSE,
                    "fields", request.fields(), "hours", request.hours(), "uses", request.uses()))
                .retrieve().body(Document.class);
        } catch (RestClientResponseException failed) {
            throw downstream(failed);
        } catch (RestClientException | IllegalStateException failed) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }
        if (response == null || response.getString("id") == null) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        return applications.insert(new Document("_id", response.getString("id")).append("recruiterId", owner)
            .append("title", "Software Engineering Internship").append("candidate", "Mira Rao")
            .append("fields", request.fields()), "internship_applications");
    }

    @PostMapping("/verify")
    Document verify(@AuthenticationPrincipal Jwt actor, @RequestBody Verification request) {
        var owner = IdentityResolver.human(actor, "recruiter");
        if (request.grantId() == null || !ConsentService.validFields(request.fields()))
            throw new IllegalArgumentException("Invalid verification request");
        if (!applications.exists(Query.query(Criteria.where("_id").is(request.grantId()).and("recruiterId").is(owner)), "internship_applications"))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        String accessId = request.accessId() == null ? UUID.randomUUID().toString() : request.accessId();
        try {
            return provider.post().uri("/api/v1/univault/disclosures")
                .headers(headers -> headers.setBearerAuth(credentials.token()))
                .body(Map.of("accessId", accessId, "grantId", request.grantId(), "subjectId", ApplicationRegistry.STUDENT,
                    "fields", request.fields(), "purpose", ApplicationRegistry.PURPOSE)).retrieve().body(Document.class);
        } catch (RestClientResponseException failed) {
            throw downstream(failed);
        } catch (RestClientException | IllegalStateException failed) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    private ResponseStatusException downstream(RestClientResponseException failed) {
        return switch (failed.getStatusCode().value()) {
            case 400 -> new ResponseStatusException(HttpStatus.BAD_REQUEST);
            case 403 -> new ResponseStatusException(HttpStatus.FORBIDDEN);
            case 404 -> new ResponseStatusException(HttpStatus.NOT_FOUND);
            default -> new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
        };
    }
}
