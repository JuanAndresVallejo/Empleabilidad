package com.example.empleabilidad.application.service;

import com.example.empleabilidad.application.dto.RefreshTokenPayload;
import com.example.empleabilidad.application.dto.RefreshTokenRecord;
import com.example.empleabilidad.application.dto.TokenPair;
import com.example.empleabilidad.application.port.in.AuthUseCase;
import com.example.empleabilidad.application.port.out.ClockPort;
import com.example.empleabilidad.application.port.out.PasswordEncoderPort;
import com.example.empleabilidad.application.port.out.RefreshTokenRepositoryPort;
import com.example.empleabilidad.application.port.out.TokenServicePort;
import com.example.empleabilidad.application.port.out.UserRepositoryPort;
import com.example.empleabilidad.domain.exception.ConflictException;
import com.example.empleabilidad.domain.exception.UnauthorizedException;
import com.example.empleabilidad.domain.model.User;
import com.example.empleabilidad.domain.model.UserRole;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.UUID;

public class AuthService implements AuthUseCase {
    private final UserRepositoryPort userRepository;
    private final PasswordEncoderPort passwordEncoder;
    private final TokenServicePort tokenService;
    private final RefreshTokenRepositoryPort refreshTokenRepository;
    private final ClockPort clockPort;

    public AuthService(UserRepositoryPort userRepository,
                       PasswordEncoderPort passwordEncoder,
                       TokenServicePort tokenService,
                       RefreshTokenRepositoryPort refreshTokenRepository,
                       ClockPort clockPort) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.refreshTokenRepository = refreshTokenRepository;
        this.clockPort = clockPort;
    }

    @Override
    public TokenPair register(String username, String email, String password, UserRole role) {
        String normalizedUsername = normalize(username);
        String normalizedEmail = normalize(email);
        if (userRepository.findByUsername(normalizedUsername).isPresent()) {
            throw new ConflictException("Username already exists");
        }
        if (userRepository.findByEmail(normalizedEmail).isPresent()) {
            throw new ConflictException("Email already exists");
        }

        String encoded = passwordEncoder.encode(password);
        User user = new User(UUID.randomUUID(), normalizedUsername, normalizedEmail, encoded, role);
        User saved = userRepository.save(user);
        TokenPair tokens = tokenService.generateTokens(saved.getId(), saved.getUsername(), saved.getRole());
        storeRefreshToken(saved.getId(), tokens.getRefreshToken());
        return tokens;
    }

    @Override
    public TokenPair login(String username, String password) {
        String normalized = normalize(username);
        User user = userRepository.findByUsername(normalized)
                .or(() -> userRepository.findByEmail(normalized))
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new UnauthorizedException("Invalid credentials");
        }

        TokenPair tokens = tokenService.generateTokens(user.getId(), user.getUsername(), user.getRole());
        storeRefreshToken(user.getId(), tokens.getRefreshToken());
        return tokens;
    }

    @Override
    public TokenPair refresh(String refreshToken) {
        RefreshTokenPayload payload = tokenService.parseRefreshToken(refreshToken);
        Instant now = clockPort.now();
        String hash = hashToken(refreshToken);
        RefreshTokenRecord existing = refreshTokenRepository.findActiveByHash(hash, now)
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

        if (!existing.getUserId().equals(payload.getUserId())) {
            throw new UnauthorizedException("Invalid refresh token");
        }

        refreshTokenRepository.revoke(existing.getId(), now);
        User user = userRepository.findById(payload.getUserId())
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));
        TokenPair tokens = tokenService.generateTokens(user.getId(), user.getUsername(), user.getRole());
        storeRefreshToken(user.getId(), tokens.getRefreshToken());
        return tokens;
    }

    @Override
    public void logout(String refreshToken) {
        RefreshTokenPayload payload = tokenService.parseRefreshToken(refreshToken);
        Instant now = clockPort.now();
        String hash = hashToken(refreshToken);
        refreshTokenRepository.findActiveByHash(hash, now)
                .filter(record -> record.getUserId().equals(payload.getUserId()))
                .ifPresent(record -> refreshTokenRepository.revoke(record.getId(), now));
    }

    private void storeRefreshToken(UUID userId, String refreshToken) {
        RefreshTokenPayload payload = tokenService.parseRefreshToken(refreshToken);
        RefreshTokenRecord record = new RefreshTokenRecord(
                UUID.randomUUID(),
                userId,
                hashToken(refreshToken),
                payload.getIssuedAt(),
                payload.getExpiresAt(),
                null
        );
        refreshTokenRepository.save(record);
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                builder.append(String.format("%02x", b));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("Hashing algorithm unavailable", ex);
        }
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        return value.trim().toLowerCase();
    }
}
