package com.lynkster.backend.auth.dto.response;

public record LoginResult(LoginResponse loginResponse, String refreshToken) {

    /**
     * Prevents authentication tokens from appearing in logs
     */
    @Override
    public String toString() {
        return "LoginResult[REDACTED]";
    }
}