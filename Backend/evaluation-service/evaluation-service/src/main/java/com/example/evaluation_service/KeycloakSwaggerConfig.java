package com.example.evaluation_service;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.OAuthFlow;
import io.swagger.v3.oas.annotations.security.OAuthFlows;
import io.swagger.v3.oas.annotations.security.OAuthScope;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Bouton "Authorize" de Swagger : connexion Keycloak (Authorization Code + PKCE, client swagger-user-service).
 * Swagger envoie ensuite "Authorization: Bearer <token>" à chaque requête.
 * Le schéma est utilisé par @OpenAPIDefinition(security = ...) dans la classe principale.
 */
@Configuration
@SecurityScheme(
        name = "keycloak",
        type = SecuritySchemeType.OAUTH2,
        flows = @OAuthFlows(
                authorizationCode = @OAuthFlow(
                        authorizationUrl = "http://localhost:8089/realms/EduManage/protocol/openid-connect/auth",
                        tokenUrl = "http://localhost:8089/realms/EduManage/protocol/openid-connect/token",
                        scopes = {
                                @OAuthScope(name = "openid", description = "OpenID Connect"),
                                @OAuthScope(name = "profile", description = "User profile"),
                                @OAuthScope(name = "email", description = "User email")
                        }
                )
        )
)
public class KeycloakSwaggerConfig {
}
