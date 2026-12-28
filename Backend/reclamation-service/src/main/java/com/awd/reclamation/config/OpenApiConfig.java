package com.awd.reclamation.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.OAuthFlow;
import io.swagger.v3.oas.models.security.OAuthFlows;
import io.swagger.v3.oas.models.security.Scopes;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger UI : http://localhost:8087/swagger-ui.html
 * (ou via la Gateway : http://localhost:8888/swagger-ui.html → "Reclamation Service")
 *
 * Bouton "Authorize" : connexion Keycloak (Authorization Code + PKCE, client swagger-user-service),
 * puis Swagger envoie "Authorization: Bearer <token>" à chaque requête.
 */
@Configuration
public class OpenApiConfig {

    private static final String KEYCLOAK = "http://localhost:8089/realms/EduManage/protocol/openid-connect";
    private static final String SCHEME = "keycloak";

    @Bean
    public OpenAPI reclamationOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("EduManage — API reclamation")
                        .description("Microservice reclamation : dépôt, suivi et traitement des réclamations "
                                + "des étudiants et des enseignants.")
                        .version("v1")
                        .contact(new Contact().name("Groupe UniCore")))
                .components(new Components().addSecuritySchemes(SCHEME, new SecurityScheme()
                        .type(SecurityScheme.Type.OAUTH2)
                        .flows(new OAuthFlows().authorizationCode(new OAuthFlow()
                                .authorizationUrl(KEYCLOAK + "/auth")
                                .tokenUrl(KEYCLOAK + "/token")
                                .scopes(new Scopes()
                                        .addString("openid", "OpenID Connect")
                                        .addString("profile", "User profile")
                                        .addString("email", "User email"))))))
                .addSecurityItem(new SecurityRequirement().addList(SCHEME));
    }
}
