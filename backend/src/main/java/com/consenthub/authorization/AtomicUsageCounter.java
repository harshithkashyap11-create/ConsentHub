package com.consenthub.authorization;

import java.time.Instant;
import java.util.Set;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.bson.Document;
import org.springframework.data.mongodb.core.query.BasicQuery;
import org.springframework.data.mongodb.core.query.Update;

/** Atomically consumes a limited grant. This primitive is not a complete authorization protocol. */
public final class AtomicUsageCounter {
    private final MongoTemplate mongo;
    public AtomicUsageCounter(MongoTemplate mongo) { this.mongo = mongo; }
    public boolean consume(String grantId, String subject, String provider, String consumer, Set<String> fields, String purpose, Instant now) {
        if (!valid(grantId) || !valid(subject) || !valid(provider) || !valid(consumer) || !valid(purpose) || now == null || fields == null || fields.isEmpty() || fields.stream().anyMatch(field -> !valid(field))) return false;
        var criteria = Criteria.where("_id").is(grantId).and("subjectId").is(subject)
            .and("providerId").is(provider).and("consumerId").is(consumer)
            .and("approvedFields").all(fields).and("purpose").is(purpose)
            .and("status").is("ACTIVE").and("expiresAt").gt(now).and("remainingUses").gt(0);
        var query = new BasicQuery(criteria.getCriteriaObject().append("$expr",
            new Document("$gt", java.util.List.of("$expiresAt", "$$NOW"))));
        return mongo.updateFirst(query, new Update().inc("remainingUses", -1), "consents").getModifiedCount() == 1;
    }
    private static boolean valid(String value) { return value != null && !value.isBlank(); }
}
