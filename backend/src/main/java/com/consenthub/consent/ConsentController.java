package com.consenthub.consent;

import com.consenthub.authorization.AuthorizationTransaction;
import com.consenthub.security.IdentityResolver;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.bson.Document;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@ConditionalOnProperty(name="consenthub.mode", havingValue="hub", matchIfMissing=true)
class ConsentController {
    private final ConsentService consent;
    private final ConsentApprovalService approval;
    private final AuthorizationTransaction authorization;

    ConsentController(ConsentService consent, ConsentApprovalService approval, AuthorizationTransaction authorization) {
        this.consent = consent;
        this.approval = approval;
        this.authorization = authorization;
    }

    record CreateRequest(String subjectId, String providerId, Set<String> fields, String purpose, int hours, int uses) {}
    record ApproveRequest(Set<String> fields, Instant expiresAt, int uses) {}
    public record AccessRequest(String accessId, String grantId, String subjectId, String consumerId, Set<String> fields, String purpose) {}

    @PostMapping("/consent-requests")
    @ResponseStatus(HttpStatus.CREATED)
    ConsentRequest request(@AuthenticationPrincipal Jwt actor, @RequestBody CreateRequest request) {
        var client = IdentityResolver.service(actor, "consumer");
        return consent.request(request.subjectId(), request.providerId(), client, request.fields(), request.purpose(), request.hours(), request.uses());
    }

    @GetMapping("/consent-requests")
    List<ConsentRequest> requests(@AuthenticationPrincipal Jwt actor) {
        return consent.requests(student(actor));
    }

    @GetMapping("/consents")
    List<Document> grants(@AuthenticationPrincipal Jwt actor) { return consent.grants(student(actor)); }

    @GetMapping("/consents/{id}")
    Document grant(@AuthenticationPrincipal Jwt actor, @PathVariable String id) { return consent.grant(student(actor), id); }

    @PostMapping("/requests/{id}/approve")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void approve(@AuthenticationPrincipal Jwt actor, @PathVariable String id, @RequestBody ApproveRequest request) {
        approval.approve(id, student(actor), request.fields(), request.expiresAt(), request.uses(), Instant.now());
    }

    @PostMapping("/requests/{id}/reject")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void reject(@AuthenticationPrincipal Jwt actor, @PathVariable String id) { consent.reject(student(actor), id); }

    @PostMapping("/consents/{id}/revoke")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void revoke(@AuthenticationPrincipal Jwt actor, @PathVariable String id) { consent.revoke(student(actor), id); }

    @GetMapping("/audit-events")
    List<Document> audit(@AuthenticationPrincipal Jwt actor) { return consent.audit(student(actor)); }

    @PostMapping("/access/preview")
    com.consenthub.policy.PolicyDecision preview(@AuthenticationPrincipal Jwt actor, @RequestBody AccessRequest request) {
        var provider = IdentityResolver.service(actor, "provider");
        if (!validId(request.grantId()) || !validId(request.subjectId()) || !validId(request.consumerId()) || !validId(request.purpose()))
            throw new IllegalArgumentException("Invalid preview request");
        return consent.preview(request.grantId(), request.subjectId(), provider, request.consumerId(), request.fields(), request.purpose());
    }

    @PostMapping("/access/authorize")
    Map<String, Boolean> authorize(@AuthenticationPrincipal Jwt actor, @RequestBody AccessRequest request) {
        var provider = IdentityResolver.service(actor, "provider");
        if (!ConsentService.validFields(request.fields()) || !validId(request.accessId()) || !validId(request.grantId())
                || !validId(request.subjectId()) || !validId(request.consumerId()) || !validId(request.purpose()))
            throw new IllegalArgumentException("Invalid authorization request");
        boolean allowed = authorization.authorize(request.accessId(), request.grantId(), request.subjectId(),
                provider, request.consumerId(), request.fields(), request.purpose(), Instant.now());
        return Map.of("allowed", allowed);
    }

    static boolean validId(String value) { return value != null && value.matches("[A-Za-z0-9_-]{1,100}"); }

    private String student(Jwt actor) { return IdentityResolver.human(actor, "student"); }
}

@RestControllerAdvice
class ConsentErrors {
    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<Map<String, String>> badRequest(IllegalArgumentException error) {
        return ResponseEntity.badRequest().body(Map.of("error", "INVALID_REQUEST", "message", error.getMessage()));
    }

    @ExceptionHandler(DuplicateKeyException.class)
    ResponseEntity<Map<String, String>> duplicate() {
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(Map.of("error", "DUPLICATE_RESOURCE", "message", "That identifier is already in use."));
    }
}
