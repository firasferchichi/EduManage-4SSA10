package com.awd.enseignant.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger UI : http://localhost:8083/swagger-ui.html
 * Aucune URL de serveur en dur : Swagger appelle l'adresse depuis laquelle il est ouvert.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI enseignantOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("EduManage — API enseignant")
                        .description("Microservice enseignant : référentiel des enseignants, départements, "
                                + "disponibilités et absences.")
                        .version("v1")
                        .contact(new Contact().name("Groupe UniCore")));
    }
}