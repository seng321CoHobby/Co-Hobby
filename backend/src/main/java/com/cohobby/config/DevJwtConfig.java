package com.cohobby.config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

/**
 * Local JWT stub (DD-03), active only with the {@code dev} profile. It signs test tokens with a
 * shared HMAC key and validates Bearer tokens with the same key, so the API keeps the same
 * boundary as with the external identity provider. It must never be enabled in a deployed
 * environment: the {@code prod} profile does not load this class.
 */
@Configuration
@Profile("dev")
@EnableConfigurationProperties(DevJwtProperties.class)
public class DevJwtConfig {

    @Bean
    SecretKey devJwtSigningKey(DevJwtProperties properties) {
        return new SecretKeySpec(properties.secret().getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    @Bean
    JwtEncoder devJwtEncoder(SecretKey devJwtSigningKey) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(devJwtSigningKey));
    }

    @Bean
    JwtDecoder devJwtDecoder(SecretKey devJwtSigningKey, DevJwtProperties properties) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(devJwtSigningKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(properties.issuer()),
                subjectIsUuid()));
        return decoder;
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
}
