package com.consenthub.consent;

import java.time.Instant;
import java.util.Set;

/** Requested bounds; identities must be verified by the caller before creation. */
public record ConsentRequest(String id, String subjectId, String providerId, String consumerId,
        Set<String> requestedFields, String purpose, Instant maximumExpiry, long maximumUses, RequestStatus status) {
    public ConsentRequest { requestedFields = Set.copyOf(requestedFields); }
    public ConsentRequest withStatus(RequestStatus next) {
        return new ConsentRequest(id, subjectId, providerId, consumerId, requestedFields, purpose, maximumExpiry, maximumUses, next);
    }
}
