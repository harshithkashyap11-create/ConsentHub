package com.consenthub.consent;

import com.consenthub.application.ApplicationRegistry;
import com.consenthub.policy.PolicyContext;
import com.consenthub.policy.PolicyDecision;
import com.consenthub.policy.PolicyEngine;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.bson.Document;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public final class ConsentService {
    private final MongoTemplate mongo;
    private final ApplicationRegistry applications;

    public ConsentService(MongoTemplate mongo, ApplicationRegistry applications) {
        this.mongo = mongo;
        this.applications = applications;
    }

    public ConsentRequest request(String subject, String provider, String consumer,
                                  Set<String> fields, String purpose, int hours, int uses) {
        if (!ApplicationRegistry.STUDENT.equals(subject) || !ApplicationRegistry.PURPOSE.equals(purpose)
                || !Set.of(1, 24, 168).contains(hours) || !Set.of(1, 5, -1).contains(uses)
                || !validFields(fields) || provider == null)
            throw new IllegalArgumentException("Invalid request");
        if (!applications.permits(provider, "provider", fields, false)
                || !applications.permits(consumer, "consumer", fields, false))
            throw new IllegalArgumentException("Application is unavailable");
        return mongo.insert(new ConsentRequest(UUID.randomUUID().toString(), subject, provider, consumer, fields,
            purpose, Instant.now().plusSeconds(hours * 3600L), uses, RequestStatus.PENDING), "consent_requests");
    }

    public PolicyDecision preview(String id, String subject, String provider, String consumer,
                                  Set<String> fields, String purpose) {
        if (!validFields(fields) || !applications.permits(provider, "provider", fields, false)
                || !applications.permits(consumer, "consumer", fields, false))
            return PolicyDecision.deny("APPLICATION_OR_FIELDS_UNAVAILABLE");
        var grant = mongo.findOne(owned(subject, id), Document.class, "consents");
        if (grant == null) return PolicyDecision.deny("GRANT_UNAVAILABLE");
        return new PolicyEngine().evaluate(new PolicyContext(grant.getString("subjectId"), grant.getString("providerId"),
            grant.getString("consumerId"), Set.copyOf(grant.getList("approvedFields", String.class)), grant.getString("purpose"),
            grant.getDate("expiresAt").toInstant(), "ACTIVE".equals(grant.getString("status")),
            ((Number) grant.get("remainingUses")).longValue(), subject, provider, consumer, fields, purpose, Instant.now()));
    }

    public List<ConsentRequest> requests(String subject) {
        return mongo.find(owned(subject, null).limit(100), ConsentRequest.class, "consent_requests");
    }

    public List<Document> grants(String subject) {
        return mongo.find(owned(subject, null).limit(100), Document.class, "consents");
    }

    public Document grant(String subject, String id) {
        var grant = mongo.findOne(owned(subject, id), Document.class, "consents");
        if (grant == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return grant;
    }

    public List<Document> audit(String subject) {
        return mongo.find(owned(subject, null).with(Sort.by(Sort.Direction.DESC, "at")).limit(100), Document.class, "audit_events");
    }

    public void reject(String subject, String id) {
        change(owned(subject, id).addCriteria(Criteria.where("status").is("PENDING")), "consent_requests", "REJECTED");
    }

    public void revoke(String subject, String id) {
        change(owned(subject, id).addCriteria(Criteria.where("status").is("ACTIVE")), "consents", "REVOKED");
    }

    private void change(Query query, String collection, String status) {
        if (mongo.updateFirst(query, new Update().set("status", status), collection).getMatchedCount() != 1)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    private Query owned(String subject, String id) {
        var criteria = Criteria.where("subjectId").is(subject);
        if (id != null) criteria.and("_id").is(id);
        return Query.query(criteria);
    }

    public static boolean validFields(Set<String> fields) {
        return fields != null && !fields.isEmpty() && fields.stream()
            .allMatch(field -> field != null && ApplicationRegistry.ACADEMIC_FIELDS.contains(field));
    }
}
