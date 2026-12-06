package com.consenthub.application;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

public final class ApplicationRegistry {
    public static final String STUDENT = "6cbf4890-dc0d-44de-a95c-753fd64f52a1";
    public static final String PURPOSE = "INTERNSHIP_ELIGIBILITY";
    public static final Set<String> ACADEMIC_FIELDS = Set.of("fullName", "branch", "graduationYear", "cgpa",
        "cgpa_at_least_8", "no_pending_subjects", "branch_it_or_cse", "graduation_year_2029");

    private final MongoTemplate mongo;

    public ApplicationRegistry(MongoTemplate mongo) { this.mongo = mongo; }

    public void seedDemo() {
        seed("talentportal", "TalentPortal", "consumer");
        seed("univault", "UniVault", "provider");
    }

    private void seed(String id, String name, String kind) {
        mongo.upsert(Query.query(Criteria.where("_id").is(id)), new Update()
            .setOnInsert("name", name).setOnInsert("kind", kind).setOnInsert("enabled", true)
            .setOnInsert("organisationId", "demo-" + id).setOnInsert("fields", List.copyOf(ACADEMIC_FIELDS)), "applications");
    }

    public boolean permits(String id, String kind, Set<String> fields, boolean lockForAuthorization) {
        Query query = Query.query(Criteria.where("_id").is(id).and("kind").is(kind).and("enabled").is(true)
            .and("fields").all(fields));
        if (lockForAuthorization) {
            return mongo.updateFirst(query, new Update().inc("decisionSequence", 1), "applications")
                .getModifiedCount() == 1;
        }
        return mongo.exists(query, "applications");
    }

    public List<Document> ownedApplications(String owner) {
        var orgs = mongo.find(Query.query(Criteria.where("owner").is(owner)), Document.class, "organisations")
            .stream().map(doc -> doc.getString("_id")).toList();
        return mongo.find(Query.query(Criteria.where("organisationId").in(orgs)), Document.class, "applications");
    }

    public void registerOrganisation(String owner, String id, String name) {
        mongo.insert(new Document(Map.of("_id", id, "name", name, "owner", owner, "approved", false)), "organisations");
    }

    public void registerApplication(String owner, String organisation, String id, String name, String kind, Set<String> fields) {
        if (!mongo.exists(Query.query(Criteria.where("_id").is(organisation).and("owner").is(owner).and("approved").is(true)), "organisations"))
            throw new org.springframework.security.access.AccessDeniedException("Approved organisation required");
        mongo.insert(new Document("_id", id).append("organisationId", organisation).append("name", name)
            .append("kind", kind).append("fields", List.copyOf(fields)).append("enabled", false), "applications");
    }

    public boolean approveOrganisation(String id) {
        return change("organisations", id, "approved", true);
    }

    public boolean enableApplication(String id, boolean enabled) {
        return change("applications", id, "enabled", enabled);
    }

    private boolean change(String collection, String id, String field, boolean value) {
        return mongo.updateFirst(Query.query(Criteria.where("_id").is(id)), new Update().set(field, value), collection)
            .getMatchedCount() == 1;
    }
}
