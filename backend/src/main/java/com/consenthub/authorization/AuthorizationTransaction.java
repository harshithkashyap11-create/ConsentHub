package com.consenthub.authorization;

import com.mongodb.MongoException;
import com.consenthub.application.ApplicationRegistry;
import java.time.Instant;
import java.util.Date;
import java.util.Set;
import org.bson.Document;
import org.springframework.dao.DataAccessException;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.mongodb.MongoTransactionManager;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.transaction.support.TransactionTemplate;

/** Persists the decision, audit event and usage change together. */
public final class AuthorizationTransaction {
    private final MongoTemplate mongo;
    private final TransactionTemplate transaction;
    private final AtomicUsageCounter counter;
    private final ApplicationRegistry applications;

    public AuthorizationTransaction(MongoTemplate mongo, MongoTransactionManager manager) {
        this(mongo, manager, null);
    }

    public AuthorizationTransaction(MongoTemplate mongo, MongoTransactionManager manager, ApplicationRegistry applications) {
        this.mongo = mongo;
        this.applications = applications;
        this.transaction = new TransactionTemplate(manager);
        this.counter = new AtomicUsageCounter(mongo);
    }

    public boolean authorize(String accessId, String grantId, String subject, String provider,
                             String consumer, Set<String> fields, String purpose, Instant now) {
        if (accessId == null || accessId.isBlank()) return false;
        for (int attempt = 0; ; attempt++) {
            try {
                return Boolean.TRUE.equals(transaction.execute(status -> {
                    var key = new Document("provider", provider).append("consumer", consumer).append("request", accessId);
                    var decision = new Document("_id", key).append("grantId", grantId);
                    mongo.insert(decision, "access_decisions");
                    boolean registered = applications == null ||
                        (applications.permits(provider, "provider", fields, false)
                            && applications.permits(consumer, "consumer", fields, false));
                    boolean allowed = registered && counter.consume(grantId, subject, provider, consumer, fields, purpose, now);
                    if (allowed && applications != null
                            && (!applications.permits(provider, "provider", fields, true)
                            || !applications.permits(consumer, "consumer", fields, true))) {
                        // Roll back consumption if an application changed while the decision was in progress.
                        status.setRollbackOnly();
                        return false;
                    }
                    mongo.insert(new Document("_id", key).append("subjectId", subject)
                        .append("providerId", provider).append("consumerId", consumer)
                        .append("grantId", grantId).append("allowed", allowed).append("at", Date.from(now)), "audit_events");
                    mongo.updateFirst(Query.query(Criteria.where("_id").is(key)),
                        new Update().set("allowed", allowed), "access_decisions");
                    return allowed;
                }));
            } catch (DataAccessException ex) {
                for (Throwable cause = ex; cause != null; cause = cause.getCause()) {
                    if (cause instanceof MongoException mongoError) {
                        if (mongoError.getCode() == 11000) return false;
                        if (attempt < 8 && mongoError.hasErrorLabel("TransientTransactionError")) break;
                        throw ex;
                    }
                    if (cause.getCause() == null) throw ex;
                }
            }
        }
    }
}
