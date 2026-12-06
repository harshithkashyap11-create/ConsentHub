package com.consenthub.policy;

import java.time.Instant;
import java.util.Set;

/** A snapshot for a policy preview; final authorization must recheck it atomically. */
public record PolicyContext(String grantSubject, String grantProvider, String grantConsumer,
        Set<String> approvedFields, String grantPurpose, Instant expiresAt, boolean active, long remainingUses,
        String subject, String provider, String consumer, Set<String> requestedFields, String purpose, Instant now) {}
