package com.riderrecruitment.security;

import com.riderrecruitment.infrastructure.persistence.entity.AdminUserEntity;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;

@Service
public class AdminJwtService {

    private final JwtEncoder jwtEncoder;
    private final SecurityProperties securityProperties;
    private final Clock clock;

    public AdminJwtService(JwtEncoder jwtEncoder, SecurityProperties securityProperties, Clock clock) {
        this.jwtEncoder = jwtEncoder;
        this.securityProperties = securityProperties;
        this.clock = clock;
    }

    public String issueAccessToken(AdminUserEntity admin) {
        Instant now = clock.instant();
        Instant expiresAt = now.plus(securityProperties.getAccessTokenTtl());
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(securityProperties.getJwtIssuer())
                .issuedAt(now)
                .expiresAt(expiresAt)
                .subject(admin.getId().toString())
                .claim("email", admin.getEmail())
                .claim("role", admin.getRole().name())
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    public long accessTokenExpiresInSeconds() {
        return securityProperties.getAccessTokenTtl().toSeconds();
    }
}
