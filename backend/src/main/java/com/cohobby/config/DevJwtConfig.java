package com.cohobby.config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

/**
 * Local JWT stub (DD-03), active with the {@code dev} profile and the {@code demo} profile. It signs
 * test tokens with a shared HMAC key and validates Bearer tokens with the same key, so the API keeps
 * the same boundary as with the external identity provider. The {@code demo} profile is only for the
 * public course demo, where the stub is the labelled "Demo sign-in" (issue #72); the {@code prod}
 * profile never loads this class.
 */
@Configuration
@Profile({"dev", "demo"})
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
                SecurityConfig.subjectIsUuid()));
        return decoder;
    }
}
