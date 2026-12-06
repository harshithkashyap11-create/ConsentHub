package com.consenthub.consent;

import java.time.Instant;
import java.util.Set;

public record ConsentGrant(String requestId, String subjectId, String providerId, String consumerId,
        Set<String> approvedFields, String purpose, Instant expiresAt, long remainingUses) {
    public ConsentGrant { approvedFields = Set.copyOf(approvedFields); }
}
