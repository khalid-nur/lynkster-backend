package com.lynkster.backend.auth.dto.event;

/**
 * Represents an event containing the user's email and password reset token
 */
public record PasswordResetEvent(
        String email,
        String passwordResetToken
) {

    @Override
    public String toString() {
        return "PasswordResetEvent[REDACTED]";
    }
}
