package com.consenthub.integration.univault;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import org.bson.Document;

final class EligibilityVerification {
    private EligibilityVerification() {}

    static Map<String, Object> disclose(Document record, Set<String> fields) {
        Map<String, Object> projected = new LinkedHashMap<>();
        for (String field : fields) {
            Object value = switch (field) {
                case "fullName", "branch", "graduationYear" -> record.get(field);
                case "cgpa" -> cgpa(record);
                case "cgpa_at_least_8" -> cgpa(record).compareTo(new BigDecimal("8.0")) >= 0;
                case "no_pending_subjects" -> record.getInteger("pendingSubjects") == 0;
                case "branch_it_or_cse" -> Set.of("IT", "CSE").contains(record.getString("branch"));
                case "graduation_year_2029" -> record.getInteger("graduationYear") == 2029;
                default -> throw new IllegalArgumentException("Unsupported disclosure");
            };
            projected.put(field, value);
        }
        if (fields.size() == 1) {
            String field = fields.iterator().next();
            return Map.of("verification", field, "result", projected.get(field));
        }
        return projected;
    }

    private static BigDecimal cgpa(Document record) { return new BigDecimal(record.getString("cgpa")); }
}
