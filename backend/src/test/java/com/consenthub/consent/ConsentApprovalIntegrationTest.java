package com.consenthub.consent;

import com.mongodb.client.MongoClients;
import java.time.Instant;
import java.util.Set;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.MongoTransactionManager;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.SimpleMongoClientDatabaseFactory;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
class ConsentApprovalIntegrationTest {
    @Container static MongoDBContainer mongo = new MongoDBContainer("mongo:7.0");
    @Test void approvalIsRecordedOnceAndCannotExpandTheRequest() {
        try (var client = MongoClients.create(mongo.getReplicaSetUrl())) {
            MongoDatabaseFactory factory = new SimpleMongoClientDatabaseFactory(client, "approval_test");
            var db = new MongoTemplate(factory);
            var service = new ConsentApprovalService(db, new MongoTransactionManager(factory));
            var now = Instant.now();
            db.insert(new ConsentRequest("r1", "s1", "univault", "talentportal", Set.of("name", "cgpa_at_least_8"), "INTERNSHIP", now.plusSeconds(3600), 2, RequestStatus.PENDING), "consent_requests");
            assertThrows(IllegalArgumentException.class, () -> service.approve("r1", "other", Set.of("name"), now.plusSeconds(60), 1, now));
            assertThrows(IllegalArgumentException.class, () -> service.approve("r1", "s1", Set.of("cgpa"), now.plusSeconds(60), 1, now));
            service.approve("r1", "s1", Set.of("cgpa_at_least_8"), now.plusSeconds(600), 1, now);
            assertThrows(IllegalArgumentException.class, () -> service.approve("r1", "s1", Set.of("name"), now.plusSeconds(60), 1, now));
            var stored = db.getCollection("consents").find(new Document("_id", "r1")).first();
            assertNotNull(stored);
            assertEquals(java.util.List.of("cgpa_at_least_8"), stored.get("approvedFields"));
            assertEquals("APPROVED", db.getCollection("consent_requests").find(new Document("_id", "r1")).first().get("status"));
        }
    }
    @Test void concurrentApprovalCreatesOnlyOneGrant() throws Exception {
        try (var client = MongoClients.create(mongo.getReplicaSetUrl())) {
            MongoDatabaseFactory factory = new SimpleMongoClientDatabaseFactory(client, "concurrent_approval_test");
            var db = new MongoTemplate(factory);
            var service = new ConsentApprovalService(db, new MongoTransactionManager(factory));
            var now = Instant.now();
            db.insert(new ConsentRequest("race", "s1", "univault", "talentportal", Set.of("name"), "INTERNSHIP", now.plusSeconds(3600), 2, RequestStatus.PENDING), "consent_requests");
            var start = new java.util.concurrent.CountDownLatch(1);
            var pool = java.util.concurrent.Executors.newFixedThreadPool(2);
            try {
                java.util.concurrent.Callable<Boolean> approve = () -> { start.await(); try { service.approve("race", "s1", Set.of("name"), now.plusSeconds(60), 1, now); return true; } catch (RuntimeException denied) { return false; } };
                var first = pool.submit(approve); var second = pool.submit(approve);
                start.countDown();
                assertNotEquals(first.get(), second.get());
                assertEquals(1, db.getCollection("consents").countDocuments());
            } finally { pool.shutdownNow(); }
        }
    }
    @Test void insertFailureRollsBackRequestTransition() {
        try (var client = MongoClients.create(mongo.getReplicaSetUrl())) {
            MongoDatabaseFactory factory = new SimpleMongoClientDatabaseFactory(client, "rollback_test");
            var db = new MongoTemplate(factory);
            var service = new ConsentApprovalService(db, new MongoTransactionManager(factory));
            var now = Instant.now();
            db.insert(new ConsentRequest("r2", "s1", "univault", "talentportal", Set.of("name"), "INTERNSHIP", now.plusSeconds(3600), 2, RequestStatus.PENDING), "consent_requests");
            db.getCollection("consents").insertOne(new Document("_id", "r2"));
            assertThrows(RuntimeException.class, () -> service.approve("r2", "s1", Set.of("name"), now.plusSeconds(60), 1, now));
            assertEquals("PENDING", db.getCollection("consent_requests").find(new Document("_id", "r2")).first().get("status"));
        }
    }
}
