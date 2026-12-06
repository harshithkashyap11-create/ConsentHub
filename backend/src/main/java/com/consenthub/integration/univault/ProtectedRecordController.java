package com.consenthub.integration.univault;

import com.consenthub.application.ApplicationRegistry;
import com.consenthub.consent.ConsentService;
import com.consenthub.integration.ClientCredentials;
import com.consenthub.security.IdentityResolver;
import java.util.Map;
import java.util.Set;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/univault")
@ConditionalOnProperty(name="consenthub.mode", havingValue="provider")
class ProtectedRecordController {
    private final MongoTemplate records;
    private final RestClient hub;
    private final ClientCredentials credentials;

    ProtectedRecordController(MongoTemplate records, @Value("${consenthub.hub-url}") String hubUrl,
                              @Value("${consenthub.token-url}") String tokenUrl,
                              @Value("${consenthub.client-secret}") String clientSecret) {
        this.records = records;
        this.hub = ClientCredentials.client(hubUrl);
        this.credentials = new ClientCredentials(tokenUrl, "univault", clientSecret);
    }

    record Disclosure(String accessId, String grantId, String subjectId, Set<String> fields, String purpose) {}
    record Decision(boolean allowed) {}

    @GetMapping
    Map<String, String> home(@AuthenticationPrincipal Jwt actor) {
        IdentityResolver.human(actor, "student");
        return Map.of("provider", "UniVault", "record", "Synthetic academic record");
    }

    @PostMapping("/disclosures")
    Map<String, Object> disclose(@AuthenticationPrincipal Jwt actor, @RequestBody Disclosure request) {
        String consumer = IdentityResolver.service(actor, "consumer");
        if (!ApplicationRegistry.STUDENT.equals(request.subjectId()) || !ConsentService.validFields(request.fields())
            || request.accessId() == null || request.grantId() == null || request.purpose() == null)
            throw new IllegalArgumentException("Invalid disclosure request");
        var record = records.findById(request.subjectId(), Document.class, "academic_records");
        if (record == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);

        Decision decision;
        try {
            decision = hub.post().uri("/api/v1/access/authorize")
                .headers(headers -> headers.setBearerAuth(credentials.token()))
                .body(Map.of("accessId", request.accessId(), "grantId", request.grantId(), "subjectId", request.subjectId(),
                    "consumerId", consumer, "fields", request.fields(), "purpose", request.purpose()))
                .retrieve().body(Decision.class);
        } catch (RestClientException | IllegalStateException failed) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Authorization unavailable");
        }
        if (decision == null || !decision.allowed()) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return EligibilityVerification.disclose(record, request.fields());
    }
}
