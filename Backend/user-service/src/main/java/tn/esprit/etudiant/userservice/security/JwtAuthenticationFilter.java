package tn.esprit.etudiant.userservice.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tn.esprit.etudiant.userservice.entities.Session;
import tn.esprit.etudiant.userservice.service.JwtService;
import tn.esprit.etudiant.userservice.repository.SessionRepository;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final SessionRepository sessionRepository;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        try {
            Claims claims = jwtService.extractClaims(token);

            Long userId = claims.get("userId", Long.class);
            Long sessionId = claims.get("sessionId", Long.class);

            if (userId == null || sessionId == null) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED,
                        "Invalid token");
                return;
            }

            Session session = sessionRepository.findByIdWithUser(sessionId)
                    .orElse(null);

            if (session == null
                    || Boolean.TRUE.equals(session.getRevoked())
                    || !session.getExpirationTime().isAfter(LocalDateTime.now())
                    || !session.getUser().getId().equals(userId)
                    || !Boolean.TRUE.equals(session.getUser().getEnabled())) {

                response.sendError(HttpServletResponse.SC_UNAUTHORIZED,
                        "Session expired or revoked");
                return;
            }

            String email = session.getUser().getEmail();
            String role = session.getUser().getRole().name();

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            email,
                            null,
                            List.of(new SimpleGrantedAuthority("ROLE_" + role))
                    );

            SecurityContextHolder.getContext()
                    .setAuthentication(authentication);

        } catch (JwtException | IllegalArgumentException e) {
            SecurityContextHolder.clearContext();
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED,
                    "Invalid or expired JWT");
            return;
        }

        filterChain.doFilter(request, response);
    }
}