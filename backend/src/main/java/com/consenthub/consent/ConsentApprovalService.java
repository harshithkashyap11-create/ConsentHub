package com.consenthub.consent;

import java.time.Instant;
import java.util.Date;
import java.util.Set;
import org.bson.Document;
import org.springframework.data.mongodb.MongoTransactionManager;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.transaction.support.TransactionTemplate;

/** Persists approval and its grant as one transaction; caller must authenticate the actor. */
public final class ConsentApprovalService {
    private final MongoTemplate mongo;
    private final TransactionTemplate transaction;
    private final ConsentLifecycle lifecycle = new ConsentLifecycle();
    public ConsentApprovalService(MongoTemplate mongo, MongoTransactionManager manager) {
        this.mongo = mongo;
        this.transaction = new TransactionTemplate(manager);
    }
    public void approve(String id, String actor, Set<String> fields, Instant expiry, long uses, Instant now) {
        transaction.executeWithoutResult(status -> {
            var request = mongo.findById(id, ConsentRequest.class, "consent_requests");
            var approval = lifecycle.approve(request, actor, fields, expiry, uses, now);
            var query = Query.query(Criteria.where("_id").is(id).and("subjectId").is(actor).and("status").is(RequestStatus.PENDING));
            if (mongo.updateFirst(query, new Update().set("status", RequestStatus.APPROVED), ConsentRequest.class, "consent_requests").getModifiedCount() != 1)
                throw new IllegalArgumentException("Request is unavailable");
            var grant = approval.grant();
            var document = new Document("_id", grant.requestId()).append("subjectId", grant.subjectId())
                    .append("providerId", grant.providerId()).append("consumerId", grant.consumerId())
                    .append("approvedFields", java.util.List.copyOf(grant.approvedFields())).append("purpose", grant.purpose())
                    .append("expiresAt", Date.from(grant.expiresAt())).append("remainingUses", grant.remainingUses()).append("status", "ACTIVE");
            mongo.insert(document, "consents");
        });
    }
}
