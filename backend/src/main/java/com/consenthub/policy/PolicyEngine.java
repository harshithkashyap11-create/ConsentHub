package com.consenthub.policy;

import java.util.List;
import java.util.Objects;

/** Evaluates a snapshot, not an authorization to disclose data. */
public final class PolicyEngine {
    private final List<AccessPolicy> rules = List.of(
        c -> result(valid(c.grantSubject()) && valid(c.grantProvider()) && valid(c.grantConsumer()) && Objects.equals(c.grantSubject(), c.subject()) && Objects.equals(c.grantProvider(), c.provider()) && Objects.equals(c.grantConsumer(), c.consumer()), "IDENTITY_MISMATCH"),
        c -> result(!c.requestedFields().isEmpty() && c.approvedFields().containsAll(c.requestedFields()), "FIELD_NOT_APPROVED"),
        c -> result(valid(c.grantPurpose()) && Objects.equals(c.grantPurpose(), c.purpose()), "PURPOSE_MISMATCH"),
        c -> result(c.active(), "NOT_ACTIVE"),
        c -> result(c.now().isBefore(c.expiresAt()), "EXPIRED"),
        c -> result(c.remainingUses() == -1 || c.remainingUses() > 0, "EXHAUSTED")
    );
    public PolicyDecision evaluate(PolicyContext context) {
        try {
            for (AccessPolicy rule : rules) {
                PolicyDecision decision = rule.evaluate(context);
                if (!decision.allowed()) return decision;
            }
            return PolicyDecision.allow();
        } catch (NullPointerException invalid) {
            return PolicyDecision.deny("INVALID_CONTEXT");
        }
    }
    private static boolean valid(String value) { return value != null && !value.isBlank(); }
    private static PolicyDecision result(boolean allowed, String reason) {
        return allowed ? PolicyDecision.allow() : PolicyDecision.deny(reason);
    }
}
