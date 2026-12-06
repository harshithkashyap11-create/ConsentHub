package com.consenthub.integration.univault;

import com.consenthub.application.ApplicationRegistry;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

@Configuration
@ConditionalOnProperty(name="consenthub.mode", havingValue="provider")
class RecordConfiguration {
    @Bean
    @ConditionalOnProperty(name="consenthub.demo", havingValue="true")
    ApplicationRunner seedSyntheticRecord(MongoTemplate records) {
        return args -> records.upsert(Query.query(Criteria.where("_id").is(ApplicationRegistry.STUDENT)),
            new Update().setOnInsert("fullName", "Mira Rao").setOnInsert("branch", "CSE")
                .setOnInsert("graduationYear", 2029).setOnInsert("cgpa", "8.72").setOnInsert("pendingSubjects", 0),
            "academic_records");
    }
}
