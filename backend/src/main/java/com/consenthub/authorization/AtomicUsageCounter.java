package com.consenthub.authorization;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.bson.Document;
import org.springframework.data.mongodb.core.query.BasicQuery;
import org.springframework.data.mongodb.core.aggregation.AggregationUpdate;

/** Atomically consumes a limited grant. This primitive is not a complete authorization protocol. */
public final class AtomicUsageCounter {
    private final MongoTemplate mongo;
    public AtomicUsageCounter(MongoTemplate mongo) { this.mongo = mongo; }
    public boolean consume(String grantId, String subject, String provider, String consumer, Set<String> fields, String purpose, Instant now) {
        if (!valid(grantId) || !valid(subject) || !valid(provider) || !valid(consumer) || !valid(purpose) || now == null || fields == null || fields.isEmpty() || fields.stream().anyMatch(field -> !valid(field))) return false;
        var criteria = Criteria.where("_id").is(grantId).and("subjectId").is(subject)
            .and("providerId").is(provider).and("consumerId").is(consumer)
            .and("approvedFields").all(fields).and("purpose").is(purpose)
            .and("status").is("ACTIVE").and("expiresAt").gt(now)
            .orOperator(Criteria.where("remainingUses").gt(0), Criteria.where("remainingUses").is(-1));
        var query = new BasicQuery(criteria.getCriteriaObject().append("$expr",
            new Document("$gt", List.of("$expiresAt", "$$NOW"))));
        // Increment the grant version on every authorization, including unlimited grants.
        var remaining = new Document("$cond", List.of(new Document("$eq", List.of("$remainingUses", -1)),
            -1, new Document("$subtract", List.of("$remainingUses", 1))));
        var version = new Document("$add", List.of(new Document("$ifNull", List.of("$version", 0)), 1));
        var consume = AggregationUpdate.from(List.of(context ->
            new Document("$set", new Document("remainingUses", remaining).append("version", version))));
        return mongo.updateFirst(query, consume, "consents").getModifiedCount() == 1;
    }
    private static boolean valid(String value) { return value != null && !value.isBlank(); }
}
