package com.example.empleabilidad.infrastructure.security;

import com.example.empleabilidad.application.dto.RefreshTokenPayload;
import com.example.empleabilidad.application.dto.TokenPair;
import com.example.empleabilidad.application.port.out.TokenServicePort;
import com.example.empleabilidad.domain.exception.UnauthorizedException;
import com.example.empleabilidad.domain.model.UserRole;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtTokenService implements TokenServicePort {
    private final Key signingKey;
    private final long accessTokenMinutes;
    private final long refreshTokenDays;

    public JwtTokenService(@Value("${app.jwt.secret}") String secret,
                           @Value("${app.jwt.access-expiration-minutes:15}") long accessTokenMinutes,
                           @Value("${app.jwt.refresh-expiration-days:7}") long refreshTokenDays) {
        if (secret == null || secret.length() < 32) {
            throw new IllegalArgumentException("app.jwt.secret must be at least 32 characters");
        }
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenMinutes = accessTokenMinutes;
        this.refreshTokenDays = refreshTokenDays;
    }

    @Override
    public TokenPair generateTokens(UUID userId, String username, UserRole role) {
        Instant now = Instant.now();
        String accessToken = Jwts.builder()
                .setSubject(username)
                .claim("uid", userId.toString())
                .claim("role", role.name())
                .claim("type", "access")
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(now.plus(accessTokenMinutes, ChronoUnit.MINUTES)))
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact();

        String refreshToken = Jwts.builder()
                .setSubject(username)
                .claim("uid", userId.toString())
                .claim("role", role.name())
                .claim("type", "refresh")
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(now.plus(refreshTokenDays, ChronoUnit.DAYS)))
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact();

        return new TokenPair(accessToken, refreshToken);
    }

    @Override
    public RefreshTokenPayload parseRefreshToken(String refreshToken) {
        Claims claims = parseToken(refreshToken);
        String type = claims.get("type", String.class);
        if (!"refresh".equals(type)) {
            throw new UnauthorizedException("Invalid refresh token");
        }
        String uid = claims.get("uid", String.class);
        try {
            UUID userId = UUID.fromString(uid);
            Instant issuedAt = claims.getIssuedAt() != null ? claims.getIssuedAt().toInstant() : null;
            Instant expiresAt = claims.getExpiration() != null ? claims.getExpiration().toInstant() : null;
            return new RefreshTokenPayload(userId, issuedAt, expiresAt);
        } catch (IllegalArgumentException ex) {
            throw new UnauthorizedException("Invalid refresh token");
        }
    }

    public Claims parseAccessToken(String token) {
        Claims claims = parseToken(token);
        String type = claims.get("type", String.class);
        if (!"access".equals(type)) {
            throw new UnauthorizedException("Invalid access token");
        }
        return claims;
    }

    private Claims parseToken(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(signingKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception ex) {
            throw new UnauthorizedException("Invalid token");
        }
    }
}
