package com.consenthub.consent;

import com.consenthub.application.ApplicationRegistry;
import com.consenthub.authorization.AuthorizationTransaction;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.MongoTransactionManager;
import org.springframework.data.mongodb.core.MongoTemplate;

@Configuration
@ConditionalOnProperty(name="consenthub.mode", havingValue="hub", matchIfMissing=true)
class HubConfiguration {
    @Bean ApplicationRegistry applications(MongoTemplate mongo) { return new ApplicationRegistry(mongo); }
    @Bean ConsentService consentService(MongoTemplate mongo, ApplicationRegistry apps) { return new ConsentService(mongo, apps); }
    @Bean MongoTransactionManager transactionManager(MongoDatabaseFactory factory) { return new MongoTransactionManager(factory); }
    @Bean ConsentApprovalService approval(MongoTemplate mongo, MongoTransactionManager transactions) { return new ConsentApprovalService(mongo, transactions); }
    @Bean AuthorizationTransaction authorization(MongoTemplate mongo, MongoTransactionManager transactions, ApplicationRegistry apps) {
        return new AuthorizationTransaction(mongo, transactions, apps);
    }
    @Bean @ConditionalOnProperty(name="consenthub.demo", havingValue="true")
    ApplicationRunner seedApplications(ApplicationRegistry apps) { return args -> apps.seedDemo(); }
}
