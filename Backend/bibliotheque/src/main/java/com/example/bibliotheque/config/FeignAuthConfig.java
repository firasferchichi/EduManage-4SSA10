package com.example.bibliotheque.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import com.example.bibliotheque.client.TechnicalTokenProvider;

import feign.RequestInterceptor;

@Configuration
public class FeignAuthConfig {

    @Bean
    public RequestInterceptor bearerTokenInterceptor(TechnicalTokenProvider technicalToken) {
        return template -> {
            var auth = SecurityContextHolder.getContext().getAuthentication();
            String token = (auth instanceof JwtAuthenticationToken jwt)
                    ? jwt.getToken().getTokenValue()
                    : technicalToken.get();          // scheduler : pas de requête HTTP
            template.header("Authorization", "Bearer " + token);
        };
    }
}