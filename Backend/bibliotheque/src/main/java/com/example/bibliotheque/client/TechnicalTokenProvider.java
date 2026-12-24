package com.example.bibliotheque.client;

import java.time.Instant;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

@Component
public class TechnicalTokenProvider {

    private final RestClient rest = RestClient.create();
    private final String tokenUrl;
    private final String clientId;
    private final String clientSecret;

    private String token;
    private Instant expiry = Instant.EPOCH;

    public TechnicalTokenProvider(@Value("${keycloak.token-url}") String tokenUrl,
                                  @Value("${keycloak.service.client-id}") String clientId,
                                  @Value("${keycloak.service.client-secret}") String clientSecret) {
        this.tokenUrl = tokenUrl;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }

    public synchronized String get() {
        if (token == null || Instant.now().isAfter(expiry.minusSeconds(20))) {
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("grant_type", "client_credentials");
            form.add("client_id", clientId);
            form.add("client_secret", clientSecret);

            Map<?, ?> res = rest.post().uri(tokenUrl)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form).retrieve().body(Map.class);

            token = (String) res.get("access_token");
            expiry = Instant.now().plusSeconds(((Number) res.get("expires_in")).longValue());
        }
        return token;
    }
}
