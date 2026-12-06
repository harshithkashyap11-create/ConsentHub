package com.consenthub.authorization;

import com.mongodb.client.MongoClients;
import java.time.Instant;
import java.util.Set;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.MongoTransactionManager;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.SimpleMongoClientDatabaseFactory;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
class AuthorizationTransactionTest {
    @Container static MongoDBContainer mongo = new MongoDBContainer("mongo:7.0");
    @Test void disabledConsumerCannotUseAnExistingGrant() {
        try (var client = MongoClients.create(mongo.getReplicaSetUrl())) {
            var factory = new SimpleMongoClientDatabaseFactory(client, "disabled_consumer_test");
            var db = new MongoTemplate(factory);
            var applications = new com.consenthub.application.ApplicationRegistry(db);
            applications.seedDemo();
            var service = new AuthorizationTransaction(db, new MongoTransactionManager(factory), applications);
            var now = Instant.now();
            var fields = Set.of("cgpa_at_least_8");
            db.getCollection("consents").insertOne(new Document("_id", "grant").append("subjectId", "student")
                .append("providerId", "univault").append("consumerId", "talentportal").append("approvedFields", java.util.List.copyOf(fields))
                .append("purpose", "INTERNSHIP").append("status", "ACTIVE").append("expiresAt", java.util.Date.from(now.plusSeconds(300)))
                .append("remainingUses", 1L));
            assertTrue(applications.enableApplication("talentportal", false));
            assertFalse(service.authorize("disabled", "grant", "student", "univault", "talentportal", fields, "INTERNSHIP", now));
            assertTrue(applications.enableApplication("talentportal", true));
            assertTrue(service.authorize("enabled", "grant", "student", "univault", "talentportal", fields, "INTERNSHIP", now));
        }
    }
    @Test void replayNeverGrantsAnotherDisclosureAndDecisionIsAudited() {
        try (var client = MongoClients.create(mongo.getReplicaSetUrl())) {
            var factory = new SimpleMongoClientDatabaseFactory(client, "authorization_test");
            var db = new MongoTemplate(factory);
            var now = Instant.now();
            db.getCollection("consents").insertOne(new Document("_id", "grant").append("subjectId", "student").append("providerId", "univault").append("consumerId", "talentportal").append("approvedFields", java.util.List.of("cgpa_at_least_8")).append("purpose", "INTERNSHIP").append("status", "ACTIVE").append("expiresAt", java.util.Date.from(now.plusSeconds(300))).append("remainingUses", 2L));
            var service = new AuthorizationTransaction(db, new MongoTransactionManager(factory));
            assertTrue(service.authorize("access-1", "grant", "student", "univault", "talentportal", Set.of("cgpa_at_least_8"), "INTERNSHIP", now));
            assertFalse(service.authorize("access-1", "grant", "student", "univault", "talentportal", Set.of("cgpa_at_least_8"), "INTERNSHIP", now));
            assertFalse(service.authorize("access-2", "grant", "student", "univault", "talentportal", Set.of("cgpa"), "INTERNSHIP", now));
            assertEquals(1L, ((Number) db.getCollection("consents").find(new Document("_id", "grant")).first().get("remainingUses")).longValue());
            assertEquals(2, db.getCollection("access_decisions").countDocuments());
            assertEquals(3, db.getCollection("audit_events").countDocuments());
            assertEquals(1, db.getCollection("audit_events").countDocuments(new Document("allowed", true)));
            assertEquals(1, db.getCollection("audit_events").countDocuments(new Document("reason", "REPLAYED_REQUEST")));
        }
    }

    @Test void identityMismatchIsAuditedWithoutConsumingAUse() {
        try (var client = MongoClients.create(mongo.getReplicaSetUrl())) {
            var factory = new SimpleMongoClientDatabaseFactory(client, "authorization_identity_mismatch_test");
            var db = new MongoTemplate(factory);
            var now = Instant.now();
            db.getCollection("consents").insertOne(new Document("_id", "grant").append("subjectId", "student")
                .append("providerId", "univault").append("consumerId", "talentportal")
                .append("approvedFields", java.util.List.of("cgpa_at_least_8")).append("purpose", "INTERNSHIP")
                .append("status", "ACTIVE").append("expiresAt", java.util.Date.from(now.plusSeconds(300)))
                .append("remainingUses", 1L));
            var service = new AuthorizationTransaction(db, new MongoTransactionManager(factory));

            assertFalse(service.authorize("identity-mismatch", "grant", "another-student", "univault",
                "talentportal", Set.of("cgpa_at_least_8"), "INTERNSHIP", now));
            assertEquals(1L, ((Number) db.getCollection("consents").find(new Document("_id", "grant")).first()
                .get("remainingUses")).longValue());
            assertEquals(1, db.getCollection("audit_events").countDocuments(new Document("reason", "IDENTITY_MISMATCH")));
        }
    }
}
