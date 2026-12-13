package com.cohobby.config;

import com.cohobby.error.ProblemWriter;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Authentication boundary (DD-03). The API is a stateless OAuth2 resource server: it validates
 * Bearer JWTs and reads the user ID from the {@code sub} claim. It never issues real tokens.
 *
 * <ul>
 *   <li>Public operations: getTags, listAvailableGroups, getSharedProjectsFeed (GET only).</li>
 *   <li>Every other operation needs a valid Bearer JWT, otherwise 401.</li>
 *   <li>OWNER/MEMBER checks are done in the service layer, which answers 403.</li>
 * </ul>
 *
 * <p>Which {@code JwtDecoder} is used depends on the profile: {@code dev} uses the local stub in
 * {@link DevJwtConfig}; {@code prod} uses the external identity provider set in application-prod.yml.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /** Paths are relative to the /api/v1 context path. */
    static final String[] PUBLIC_GET_ENDPOINTS = {"/tags", "/groups", "/feed/projects"};

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http,
                                            Environment environment,
                                            AuthenticationEntryPoint problemAuthenticationEntryPoint,
                                            AccessDeniedHandler problemAccessDeniedHandler) throws Exception {
        boolean devProfile = environment.acceptsProfiles(Profiles.of("dev | demo"));

        http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> {
                    auth.requestMatchers(HttpMethod.GET, PUBLIC_GET_ENDPOINTS).permitAll();
                    auth.requestMatchers("/error").permitAll();
                    if (devProfile) {
                        auth.requestMatchers(HttpMethod.POST, "/dev/token").permitAll();
                    }
                    auth.anyRequest().authenticated();
                })
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(Customizer.withDefaults())
                        .authenticationEntryPoint(problemAuthenticationEntryPoint)
                        .accessDeniedHandler(problemAccessDeniedHandler))
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(problemAuthenticationEntryPoint)
                        .accessDeniedHandler(problemAccessDeniedHandler));

        return http.build();
    }

    /**
     * Rejects a token whose {@code sub} is not a UUID with 401, so controllers can parse it safely.
     * Spring Boot adds this bean to the decoder it builds from {@code issuer-uri} (prod);
     * {@link DevJwtConfig} adds it to the dev decoder itself.
     */
    @Bean
    OAuth2TokenValidator<Jwt> subjectIsUuidValidator() {
        return subjectIsUuid();
    }

    /** User IDs in the contract are UUIDs, so the {@code sub} claim must be one. */
    static OAuth2TokenValidator<Jwt> subjectIsUuid() {
        OAuth2Error error = new OAuth2Error("invalid_token", "The sub claim must be a UUID", null);
        return jwt -> {
            try {
                UUID.fromString(jwt.getSubject());
                return OAuth2TokenValidatorResult.success();
            } catch (IllegalArgumentException | NullPointerException ex) {
                return OAuth2TokenValidatorResult.failure(error);
            }
        };
    }

    /** 401 as application/problem+json, for a missing, expired or invalid Bearer token. */
    @Bean
    AuthenticationEntryPoint problemAuthenticationEntryPoint(ProblemWriter problemWriter) {
        return (request, response, ex) -> {
            boolean badToken = ex instanceof InvalidBearerTokenException;
            response.setHeader("WWW-Authenticate", badToken ? "Bearer error=\"invalid_token\"" : "Bearer");
            problemWriter.write(response, HttpStatus.UNAUTHORIZED, "Unauthorized",
                    badToken ? "INVALID_TOKEN" : "UNAUTHENTICATED",
                    badToken ? "The Bearer token is invalid or has expired."
                            : "This operation requires a Bearer token.");
        };
    }

    /** 403 as application/problem+json, when a filter-level rule denies an authenticated user. */
    @Bean
    AccessDeniedHandler problemAccessDeniedHandler(ProblemWriter problemWriter) {
        return (request, response, ex) -> problemWriter.write(response, HttpStatus.FORBIDDEN, "Forbidden",
                "FORBIDDEN", "You are not allowed to perform this operation.");
    }

    /** Lets the web frontend (Vite dev server by default) call the API from another origin. */
    @Bean
    CorsConfigurationSource corsConfigurationSource(
            @Value("${cohobby.cors.allowed-origins:http://localhost:5173}") List<String> allowedOrigins) {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(allowedOrigins);
        cors.setAllowedMethods(List.of("GET", "POST", "PATCH", "PUT", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        cors.setMaxAge(3600L);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", cors);
        return source;
    }
}
