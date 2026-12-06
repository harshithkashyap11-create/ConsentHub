package com.consenthub.consent;

import java.time.Instant;
import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ConsentLifecycleTest {
    private static final Instant NOW = Instant.parse("2026-12-06T12:00:00Z");
    private final ConsentLifecycle lifecycle = new ConsentLifecycle();
    private ConsentRequest request() {
        return new ConsentRequest("request-1", "student-1", "univault", "talentportal", Set.of("name", "cgpa_at_least_8"), "INTERNSHIP", NOW.plusSeconds(3600), 5, RequestStatus.PENDING);
    }
    @Test void ownerCanApproveSubsetWithNarrowerLimits() {
        var approval = lifecycle.approve(request(), "student-1", Set.of("cgpa_at_least_8"), NOW.plusSeconds(600), 1, NOW);
        var grant = approval.grant();
        assertEquals(RequestStatus.APPROVED, approval.request().status());
        assertThrows(IllegalArgumentException.class, () -> lifecycle.approve(approval.request(), "student-1", Set.of("name"), NOW.plusSeconds(60), 1, NOW));
        assertEquals(Set.of("cgpa_at_least_8"), grant.approvedFields());
        assertEquals(1, grant.remainingUses());
        assertEquals(NOW.plusSeconds(600), grant.expiresAt());
    }
    @Test void otherStudentCannotApprove() {
        assertThrows(IllegalArgumentException.class, () -> lifecycle.approve(request(), "student-2", Set.of("name"), NOW.plusSeconds(60), 1, NOW));
    }
    @Test void approvalCannotExpandFieldsDurationOrUses() {
        var r = request();
        assertThrows(IllegalArgumentException.class, () -> lifecycle.approve(r, "student-1", Set.of("cgpa"), NOW.plusSeconds(60), 1, NOW));
        assertThrows(IllegalArgumentException.class, () -> lifecycle.approve(r, "student-1", Set.of(), NOW.plusSeconds(60), 1, NOW));
        assertThrows(IllegalArgumentException.class, () -> lifecycle.approve(r, "student-1", Set.of("name"), NOW.plusSeconds(3601), 1, NOW));
        assertThrows(IllegalArgumentException.class, () -> lifecycle.approve(r, "student-1", Set.of("name"), NOW, 1, NOW));
        assertThrows(IllegalArgumentException.class, () -> lifecycle.approve(r, "student-1", Set.of("name"), NOW.plusSeconds(60), 6, NOW));
        assertThrows(IllegalArgumentException.class, () -> lifecycle.approve(r, "student-1", Set.of("name"), NOW.plusSeconds(60), 0, NOW));
    }
    @Test void resolvedRequestCannotBeApprovedAgain() {
        var r = request();
        var rejected = lifecycle.reject(r, "student-1");
        assertEquals(RequestStatus.REJECTED, rejected.status());
        assertThrows(IllegalArgumentException.class, () -> lifecycle.approve(rejected, "student-1", Set.of("name"), NOW.plusSeconds(60), 1, NOW));
    }
    @Test void onlyOwnerCanReject() {
        assertThrows(IllegalArgumentException.class, () -> lifecycle.reject(request(), "student-2"));
    }
}
