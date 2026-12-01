package com.awd.reclamation.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger UI : http://localhost:8087/swagger-ui.html
 * (ou via la Gateway : http://localhost:8888/swagger-ui.html → "Reclamation Service")
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI reclamationOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("EduManage — API reclamation")
                        .description("Microservice reclamation : dépôt, suivi et traitement des réclamations "
                                + "des étudiants et des enseignants.")
                        .version("v1")
                        .contact(new Contact().name("Groupe UniCore")));
    }
}
