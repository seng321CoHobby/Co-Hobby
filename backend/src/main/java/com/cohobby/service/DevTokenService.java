package com.cohobby.service;

import com.cohobby.config.DevJwtProperties;
import com.cohobby.dto.DevTokenResponse;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

/** Issues signed test tokens for the local JWT stub. Exists only in the {@code dev} and {@code demo} profiles. */
@Service
@Profile({"dev", "demo"})
public class DevTokenService {

    private final JwtEncoder jwtEncoder;
    private final DevJwtProperties properties;
    private final Clock clock;

    @Autowired
    public DevTokenService(JwtEncoder jwtEncoder, DevJwtProperties properties) {
        this(jwtEncoder, properties, Clock.systemUTC());
    }

    DevTokenService(JwtEncoder jwtEncoder, DevJwtProperties properties, Clock clock) {
        this.jwtEncoder = jwtEncoder;
        this.properties = properties;
        this.clock = clock;
    }

    /** Issues a token whose {@code sub} is the given user ID, or a new random one when it is null. */
    public DevTokenResponse issueToken(UUID requestedUserId) {
        UUID userId = requestedUserId != null ? requestedUserId : UUID.randomUUID();
        Instant now = clock.instant();
        Instant expiresAt = now.plus(properties.ttl());
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(properties.issuer())
                .subject(userId.toString())
                .issuedAt(now)
                .expiresAt(expiresAt)
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new DevTokenResponse(token, "Bearer", userId, expiresAt);
    }
}
