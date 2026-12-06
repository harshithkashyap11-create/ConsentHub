package com.consenthub.authorization;

import com.consenthub.application.ApplicationRegistry;
import com.consenthub.policy.PolicyContext;
import com.consenthub.policy.PolicyEngine;
import com.mongodb.MongoException;
import java.time.Instant;
import java.util.Date;
import java.util.Set;
import java.util.UUID;
import org.bson.Document;
import org.springframework.dao.DataAccessException;
import org.springframework.data.mongodb.MongoTransactionManager;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.transaction.support.TransactionTemplate;

/** Evaluates the policy and records a decision, audit event and usage change together. */
public final class AuthorizationTransaction {
    private final MongoTemplate mongo;
    private final TransactionTemplate transaction;
    private final AtomicUsageCounter counter;
    private final ApplicationRegistry applications;
    private final PolicyEngine policy;

    public AuthorizationTransaction(MongoTemplate mongo, MongoTransactionManager manager) {
        this(mongo, manager, null);
    }

    public AuthorizationTransaction(MongoTemplate mongo, MongoTransactionManager manager, ApplicationRegistry applications) {
        this.mongo = mongo;
        this.applications = applications;
        this.transaction = new TransactionTemplate(manager);
        this.counter = new AtomicUsageCounter(mongo);
        this.policy = new PolicyEngine();
    }

    public boolean authorize(String accessId, String grantId, String subject, String provider,
                             String consumer, Set<String> fields, String purpose, Instant now) {
        if (accessId == null || accessId.isBlank()) return false;
        var key = new Document("provider", provider).append("consumer", consumer).append("request", accessId);
        for (int attempt = 0; ; attempt++) {
            try {
                boolean allowed = Boolean.TRUE.equals(transaction.execute(status -> {
                    mongo.insert(new Document("_id", key).append("grantId", grantId), "access_decisions");
                    String denial = policyDenial(grantId, subject, provider, consumer, fields, purpose, now);
                    if (denial == null && applications != null
                            && (!applications.permits(provider, "provider", fields, true)
                            || !applications.permits(consumer, "consumer", fields, true))) {
                        denial = "APPLICATION_DISABLED";
                    }
                    boolean granted = denial == null
                            && counter.consume(grantId, subject, provider, consumer, fields, purpose, now);
                    if (denial == null && !granted) denial = "POLICY_DENIED";
                    mongo.insert(auditEvent(key, subject, grantId, granted, denial, now), "audit_events");
                    mongo.updateFirst(Query.query(Criteria.where("_id").is(key)),
                        new Update().set("allowed", granted).set("reason", denial), "access_decisions");
                    return granted;
                }));
                return allowed;
            } catch (DataAccessException ex) {
                MongoException mongoError = findMongoException(ex);
                if (mongoError == null) throw ex;
                if (mongoError.getCode() == 11000) {
                    recordDeniedReplay(key, subject, grantId, now);
                    return false;
                }
                if (attempt < 8 && mongoError.hasErrorLabel("TransientTransactionError")) continue;
                throw ex;
            }
        }
    }

    private String policyDenial(String grantId, String subject, String provider, String consumer,
                                Set<String> fields, String purpose, Instant now) {
        Document grant = mongo.findById(grantId, Document.class, "consents");
        if (grant == null) return "GRANT_UNAVAILABLE";
        try {
            var context = new PolicyContext(grant.getString("subjectId"), grant.getString("providerId"),
                grant.getString("consumerId"), Set.copyOf(grant.getList("approvedFields", String.class)),
                grant.getString("purpose"), grant.getDate("expiresAt").toInstant(),
                "ACTIVE".equals(grant.getString("status")), ((Number) grant.get("remainingUses")).longValue(),
                subject, provider, consumer, fields, purpose, now);
            var decision = policy.evaluate(context);
            return decision.allowed() ? null : decision.reason();
        } catch (RuntimeException invalidGrant) {
            return "INVALID_GRANT";
        }
    }

    private Document auditEvent(Document key, String subject, String grantId, boolean allowed,
                                String reason, Instant at) {
        return new Document("_id", UUID.randomUUID().toString()).append("accessId", key.get("request"))
            .append("subjectId", subject).append("providerId", key.get("provider"))
            .append("consumerId", key.get("consumer")).append("grantId", grantId)
            .append("allowed", allowed).append("reason", reason).append("at", Date.from(at));
    }

    private void recordDeniedReplay(Document key, String subject, String grantId, Instant now) {
        mongo.insert(auditEvent(key, subject, grantId, false, "REPLAYED_REQUEST", now), "audit_events");
    }

    private MongoException findMongoException(Throwable error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause())
            if (cause instanceof MongoException mongoException) return mongoException;
        return null;
    }
}
