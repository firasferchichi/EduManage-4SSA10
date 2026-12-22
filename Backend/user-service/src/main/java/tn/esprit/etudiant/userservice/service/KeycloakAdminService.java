package tn.esprit.etudiant.userservice.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Service
public class KeycloakAdminService {

    private final RestClient rest;
    private final String realm;
    private final String adminUsername;
    private final String adminPassword;

    public KeycloakAdminService(
            @Value("${keycloak.server-url}") String serverUrl,
            @Value("${keycloak.realm}") String realm,
            @Value("${keycloak.admin.username}") String adminUsername,
            @Value("${keycloak.admin.password}") String adminPassword) {
        this.rest = RestClient.builder().baseUrl(serverUrl).build();
        this.realm = realm;
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
    }

    /** Token de l'admin du realm master (client admin-cli). */
    private String adminToken() {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "password");
        form.add("client_id", "admin-cli");
        form.add("username", adminUsername);
        form.add("password", adminPassword);

        Map<?, ?> res = rest.post()
                .uri("/realms/master/protocol/openid-connect/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(Map.class);
        return (String) res.get("access_token");
    }
    /** Client déjà configuré avec le header Authorization: Bearer <token>. */
    private RestClient authed(String token) {
        return rest.mutate()
                .defaultHeaders(h -> h.setBearerAuth(token))
                .build();
    }

    /** Crée le compte, attribue le rôle, renvoie l'id Keycloak (sub). */
    public String createUser(String username, String email, String firstName,
                             String lastName, String password, String role) {
        String token = adminToken();
        RestClient client = authed(token);

        Map<String, Object> body = Map.of(
                "username", username,
                "email", email,
                "firstName", firstName,
                "lastName", lastName,
                "enabled", true,
                "emailVerified", true,
                "credentials", List.of(Map.of(
                        "type", "password", "value", password, "temporary", false))
        );

        ResponseEntity<Void> resp;
        try {
            resp = client.post()
                    .uri("/admin/realms/{r}/users", realm)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.Conflict e) {
            throw new IllegalArgumentException("Username or email already exists in Keycloak");
        }

        String location = resp.getHeaders().getLocation().toString();
        String userId = location.substring(location.lastIndexOf('/') + 1);

        try {
            assignRealmRole(client, userId, role);
        } catch (RuntimeException e) {
            deleteUser(userId); // on annule la création du compte
            throw e;
        }
        return userId;
    }

    private void assignRealmRole(RestClient client, String userId, String roleName) {
        Map<?, ?> role = client.get()
                .uri("/admin/realms/{r}/roles/{role}", realm, roleName)
                .retrieve()
                .body(Map.class);

        client.post()
                .uri("/admin/realms/{r}/users/{id}/role-mappings/realm", realm, userId)
                .contentType(MediaType.APPLICATION_JSON)
                .body(List.of(Map.of("id", role.get("id"), "name", role.get("name"))))
                .retrieve()
                .toBodilessEntity();
    }

    public void updateUser(String userId, String email, String firstName, String lastName) {
        authed(adminToken()).put()
                .uri("/admin/realms/{r}/users/{id}", realm, userId)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("email", email, "firstName", firstName, "lastName", lastName))
                .retrieve()
                .toBodilessEntity();
    }

    public void setEnabled(String userId, boolean enabled) {
        authed(adminToken()).put()
                .uri("/admin/realms/{r}/users/{id}", realm, userId)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("enabled", enabled))
                .retrieve()
                .toBodilessEntity();
    }

    public void deleteUser(String userId) {
        authed(adminToken()).delete()
                .uri("/admin/realms/{r}/users/{id}", realm, userId)
                .retrieve()
                .toBodilessEntity();
    }
}