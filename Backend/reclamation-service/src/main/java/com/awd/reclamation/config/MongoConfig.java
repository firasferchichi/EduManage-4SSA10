package com.awd.reclamation.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

/**
 * Active le remplissage automatique de @CreatedDate et @LastModifiedDate.
 */
@Configuration
@EnableMongoAuditing
public class MongoConfig {
}
