package com.lynkster.backend.auth.service;

import com.lynkster.backend.auth.entity.RefreshToken;
import com.lynkster.backend.user.entity.User;

import java.util.UUID;

public interface RefreshTokenService {

    /**
     * Creates and stores a refresh token for the user
     */
    String createRefreshToken(User user);

    /**
     * Validates the refresh token and returns its database record
     */
    RefreshToken validateRefreshToken(String token);

    /**
     * Revokes an individual refresh token
     */
    void revokeRefreshToken(String token);

    /**
     * Revokes all refresh tokens belonging to a user
     */
    void revokeAllUserTokens(UUID userId);
}
