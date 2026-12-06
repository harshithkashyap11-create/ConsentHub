package com.consenthub.consent;

import java.time.Instant;
import java.util.Set;

/** Pure transition logic. Persist the request and grant atomically before use. */
public final class ConsentLifecycle {
    public record Approval(ConsentRequest request, ConsentGrant grant) {}
    public Approval approve(ConsentRequest request, String actor, Set<String> fields, Instant expiry, long uses, Instant now) {
        checkPendingOwner(request, actor);
        if (fields == null || fields.isEmpty() || fields.stream().anyMatch(f -> f == null || f.isBlank())
                || !request.requestedFields().containsAll(fields) || expiry == null || now == null
                || request.maximumExpiry() == null || !expiry.isAfter(now) || expiry.isAfter(request.maximumExpiry())
                || !withinUsageLimit(uses, request.maximumUses())) throw new IllegalArgumentException("Invalid approval bounds");
        var grant = new ConsentGrant(request.id(), request.subjectId(), request.providerId(), request.consumerId(), fields, request.purpose(), expiry, uses);
        return new Approval(request.withStatus(RequestStatus.APPROVED), grant);
    }
    public ConsentRequest reject(ConsentRequest request, String actor) {
        checkPendingOwner(request, actor);
        return request.withStatus(RequestStatus.REJECTED);
    }
    private boolean withinUsageLimit(long uses, long maximum) {
        if (maximum == -1) return uses == -1 || uses > 0;
        return uses > 0 && uses <= maximum;
    }

    private void checkPendingOwner(ConsentRequest request, String actor) {
        if (request == null || actor == null || actor.isBlank() || !actor.equals(request.subjectId()) || request.status() != RequestStatus.PENDING)
            throw new IllegalArgumentException("Request is unavailable");
    }
}
