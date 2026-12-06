package com.consenthub.policy;

import java.time.Instant;
import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PolicyEngineTest {
    private final Instant now = Instant.parse("2026-01-01T00:00:00Z");
    private PolicyContext context(String subject, String consumer, Set<String> fields, String purpose, Instant expiry, boolean active, long uses) {
        return new PolicyContext("student-1", "univault", "talentportal", Set.of("cgpa_at_least_8"), "INTERNSHIP", expiry, active, uses,
            subject, "univault", consumer, fields, purpose, now);
    }
    @Test void permitsOnlyMatchingActiveGrant() {
        assertTrue(new PolicyEngine().evaluate(context("student-1", "talentportal", Set.of("cgpa_at_least_8"), "INTERNSHIP", now.plusSeconds(60), true, 1)).allowed());
    }
    @Test void rejectsDifferentSubjectOrConsumer() {
        var engine = new PolicyEngine();
        assertFalse(engine.evaluate(context("student-2", "talentportal", Set.of("cgpa_at_least_8"), "INTERNSHIP", now.plusSeconds(60), true, 1)).allowed());
        assertFalse(engine.evaluate(context("student-1", "other", Set.of("cgpa_at_least_8"), "INTERNSHIP", now.plusSeconds(60), true, 1)).allowed());
    }
    @Test void rejectsExtraFieldsAndWrongPurpose() {
        var engine = new PolicyEngine();
        assertFalse(engine.evaluate(context("student-1", "talentportal", Set.of("cgpa"), "INTERNSHIP", now.plusSeconds(60), true, 1)).allowed());
        assertFalse(engine.evaluate(context("student-1", "talentportal", Set.of("cgpa_at_least_8"), "OTHER", now.plusSeconds(60), true, 1)).allowed());
    }
    @Test void rejectsMissingIdentity() {
        assertFalse(new PolicyEngine().evaluate(context(null, "talentportal", Set.of("cgpa_at_least_8"), "INTERNSHIP", now.plusSeconds(60), true, 1)).allowed());
        var missing = new PolicyContext(null, "univault", "talentportal", Set.of("cgpa_at_least_8"), "INTERNSHIP", now.plusSeconds(60), true, 1, null, "univault", "talentportal", Set.of("cgpa_at_least_8"), "INTERNSHIP", now);
        assertFalse(new PolicyEngine().evaluate(missing).allowed());
    }
    @Test void rejectsExpiredRevokedAndExhaustedGrants() {
        var engine = new PolicyEngine();
        assertFalse(engine.evaluate(context("student-1", "talentportal", Set.of("cgpa_at_least_8"), "INTERNSHIP", now, true, 1)).allowed());
        assertFalse(engine.evaluate(context("student-1", "talentportal", Set.of("cgpa_at_least_8"), "INTERNSHIP", now.plusSeconds(60), false, 1)).allowed());
        assertFalse(engine.evaluate(context("student-1", "talentportal", Set.of("cgpa_at_least_8"), "INTERNSHIP", now.plusSeconds(60), true, 0)).allowed());
    }
}
