package com.lynkster.backend.auth.service.impl;

import com.lynkster.backend.auth.entity.RefreshToken;
import com.lynkster.backend.auth.repository.RefreshTokenRepository;
import com.lynkster.backend.auth.service.RefreshTokenService;
import com.lynkster.backend.common.exception.RefreshTokenException;
import com.lynkster.backend.security.JwtTokenService;
import com.lynkster.backend.user.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtTokenService jwtTokenService;

    /**
     * Creates and stores a refresh token for the user
     */
    @Override
    @Transactional
    public String createRefreshToken(User user) {

        // Generate a unique refresh token identifier
        UUID tokenId = UUID.randomUUID();

        // Generate the JWT refresh token
        String token = jwtTokenService.generateRefreshToken(
                user.getId(),
                tokenId
        );

        // Extract the expiration time from the generated token
        Claims claims = jwtTokenService.validateRefreshToken(token);
        Instant expiresAt = jwtTokenService.getRefreshTokenExpiration(claims);

        // Create the refresh token database record
        RefreshToken refreshToken = RefreshToken.builder()
                .id(tokenId)
                .user(user)
                .expiresAt(expiresAt)
                .createdAt(Instant.now())
                .revoked(false)
                .build();

        // Store the refresh token session
        refreshTokenRepository.save(refreshToken);

        return token;
    }

    /**
     * Validates the refresh token and returns its database record
     */
    @Override
    @Transactional(readOnly = true)
    public RefreshToken validateRefreshToken(String token) {

        // Check if the refresh token is missing
        if (token == null || token.isBlank()) {
            throw new RefreshTokenException("Refresh token is required");
        }

        UUID tokenId;
        UUID userId;
        Instant expiresAt;

        try {

            // Validate the JWT refresh token
            Claims claims = jwtTokenService.validateRefreshToken(token);

            // Extract the refresh token claims
            tokenId = jwtTokenService.getRefreshTokenId(claims);
            userId = jwtTokenService.getRefreshTokenUserId(claims);
            expiresAt = jwtTokenService.getRefreshTokenExpiration(claims);

        } catch (ExpiredJwtException ex) {
            throw new RefreshTokenException("Refresh token has expired", ex);

        } catch (JwtException | IllegalArgumentException ex) {
            throw new RefreshTokenException("Invalid refresh token", ex);
        }

        // Find the refresh token in the database
        RefreshToken refreshToken = refreshTokenRepository.findById(tokenId)
                .orElseThrow(() ->
                        new RefreshTokenException("Invalid refresh token"));

        // Check if the refresh token has been revoked
        if (refreshToken.isRevoked()) {
            throw new RefreshTokenException("Refresh token has been revoked");
        }

        // Check if the refresh token has expired
        if (!refreshToken.getExpiresAt().isAfter(Instant.now())) {
            throw new RefreshTokenException("Refresh token has expired");
        }

        // Ensure the token belongs to the correct user
        if (!refreshToken.getUser().getId().equals(userId)) {
            throw new RefreshTokenException("Invalid refresh token");
        }

        // Ensure the expiration matches the stored token
        if (!refreshToken.getExpiresAt().equals(expiresAt)) {
            throw new RefreshTokenException("Invalid refresh token");
        }

        // Ensure the user's email is verified
        if (!refreshToken.getUser().isEmailVerified()) {
            throw new RefreshTokenException("User account is not verified");
        }

        return refreshToken;
    }

    /**
     * Revokes an individual refresh token
     */
    @Override
    @Transactional
    public void revokeRefreshToken(String token) {

        // Ignore missing refresh tokens
        if (token == null || token.isBlank()) {
            return;
        }

        UUID tokenId;
        UUID userId;

        try {

            // Validate the JWT refresh token
            Claims claims = jwtTokenService.validateRefreshToken(token);

            // Extract the refresh token identifier and owner
            tokenId = jwtTokenService.getRefreshTokenId(claims);
            userId = jwtTokenService.getRefreshTokenUserId(claims);

        } catch (JwtException | IllegalArgumentException ex) {
            return;
        }

        // Find and revoke the refresh token
        refreshTokenRepository.findById(tokenId)
                .ifPresent(refreshToken -> {

                    // Ensure the token belongs to the correct user
                    if (!refreshToken.getUser().getId().equals(userId)) {
                        return;
                    }

                    // Revoke the token if it is not already revoked
                    if (!refreshToken.isRevoked()) {
                        refreshToken.setRevoked(true);
                        refreshToken.setRevokedAt(Instant.now());

                        refreshTokenRepository.save(refreshToken);
                    }
                });
    }

    /**
     * Revokes all refresh tokens belonging to a user
     */
    @Override
    @Transactional
    public void revokeAllUserTokens(UUID userId) {

        // Find all non-revoked refresh tokens belonging to the user
        List<RefreshToken> refreshTokens = refreshTokenRepository.findAllByUser_IdAndRevokedFalse(userId);

        // Return if the user has no tokens to revoke
        if (refreshTokens.isEmpty()) {
            return;
        }

        Instant revokedAt = Instant.now();

        // Revoke all refresh tokens
        for (RefreshToken refreshToken : refreshTokens) {
            refreshToken.setRevoked(true);
            refreshToken.setRevokedAt(revokedAt);
        }

        // Save the updated refresh tokens
        refreshTokenRepository.saveAll(refreshTokens);
    }
}
