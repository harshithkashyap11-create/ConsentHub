package com.consenthub.authorization;

import com.mongodb.client.MongoClients;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.CountDownLatch;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
class AtomicUsageCounterTest {
    @Container static MongoDBContainer mongo = new MongoDBContainer("mongo:7.0");
    @Test void unlimitedGrantPermitsRepeatedUseUntilRevoked() {
        try (var client = MongoClients.create(mongo.getReplicaSetUrl())) {
            var db = new MongoTemplate(client, "unlimited_test");
            var now = Instant.now();
            db.getCollection("consents").insertOne(new Document("_id", "unlimited").append("subjectId", "student-1")
                .append("providerId", "univault").append("consumerId", "talentportal")
                .append("approvedFields", java.util.List.of("cgpa_at_least_8")).append("purpose", "INTERNSHIP")
                .append("status", "ACTIVE").append("expiresAt", java.util.Date.from(now.plusSeconds(300)))
                .append("remainingUses", -1L));
            var counter = new AtomicUsageCounter(db);
            for (int use = 0; use < 6; use++) {
                assertTrue(counter.consume("unlimited", "student-1", "univault", "talentportal", Set.of("cgpa_at_least_8"), "INTERNSHIP", now));
            }
            db.getCollection("consents").updateOne(new Document("_id", "unlimited"),
                new Document("$set", new Document("status", "REVOKED")));
            assertFalse(counter.consume("unlimited", "student-1", "univault", "talentportal", Set.of("cgpa_at_least_8"), "INTERNSHIP", now));
        }
    }
    @Test void refusesMismatchedExpiredAndRevokedGrantsWithoutConsuming() {
        try (var client = MongoClients.create(mongo.getReplicaSetUrl())) {
            var db = new MongoTemplate(client, "consenthub_test");
            db.getCollection("consents").drop();
            db.getCollection("consents").insertOne(new Document("_id", "grant-2").append("subjectId", "student-1").append("providerId", "univault").append("consumerId", "talentportal").append("approvedFields", java.util.List.of("cgpa_at_least_8")).append("purpose", "INTERNSHIP").append("status", "ACTIVE").append("expiresAt", java.util.Date.from(Instant.now().plusSeconds(300))).append("remainingUses", 1L));
            var counter = new AtomicUsageCounter(db);
            assertFalse(counter.consume("grant-2", "student-2", "univault", "talentportal", Set.of("cgpa_at_least_8"), "INTERNSHIP", Instant.now()));
            assertFalse(counter.consume("grant-2", "student-1", "univault", "talentportal", Set.of("cgpa"), "INTERNSHIP", Instant.now()));
            assertFalse(counter.consume("grant-2", "student-1", "univault", "talentportal", Set.of("cgpa_at_least_8"), "OTHER", Instant.now()));
            assertFalse(counter.consume("grant-2", "student-1", "univault", "talentportal", Set.of("cgpa_at_least_8"), "INTERNSHIP", Instant.now().plusSeconds(600)));
            db.getCollection("consents").updateOne(new Document("_id", "grant-2"), new Document("$set", new Document("status", "REVOKED")));
            assertFalse(counter.consume("grant-2", "student-1", "univault", "talentportal", Set.of("cgpa_at_least_8"), "INTERNSHIP", Instant.now()));
            assertEquals(1L, ((Number)db.getCollection("consents").find(new Document("_id", "grant-2")).first().get("remainingUses")).longValue());
        }
    }
    @Test void oneOfOneHundredConcurrentRequestsConsumesSingleUse() throws Exception {
        try (var client = MongoClients.create(mongo.getReplicaSetUrl())) {
            var db = new MongoTemplate(client, "consenthub_test");
            db.getCollection("consents").drop();
            db.getCollection("consents").insertOne(new Document("_id", "grant-1").append("subjectId", "student-1").append("providerId", "univault").append("consumerId", "talentportal").append("approvedFields", java.util.List.of("cgpa_at_least_8")).append("purpose", "INTERNSHIP").append("status", "ACTIVE").append("expiresAt", java.util.Date.from(Instant.now().plusSeconds(300))).append("remainingUses", 1L));
            var counter = new AtomicUsageCounter(db);
            var start = new CountDownLatch(1);
            var pool = Executors.newFixedThreadPool(32);
            try {
                var results = new ArrayList<java.util.concurrent.Future<Boolean>>();
                for (int i = 0; i < 100; i++) results.add(pool.submit(() -> { start.await(); return counter.consume("grant-1", "student-1", "univault", "talentportal", Set.of("cgpa_at_least_8"), "INTERNSHIP", Instant.now()); }));
                start.countDown();
                int allowed = 0;
                for (var result : results) if (result.get()) allowed++;
                assertEquals(1, allowed);
            } finally { pool.shutdownNow(); }
            assertEquals(0L, ((Number)db.getCollection("consents").find(new Document("_id", "grant-1")).first().get("remainingUses")).longValue());
        }
    }
}
