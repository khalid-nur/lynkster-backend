package com.lynkster.backend.auth.service;

public interface PasswordResetService {

    /**
     * Processes a password reset request for the provided email
     */
    void forgotPassword(String email);

    /**
     * Resets the user's password using a valid password reset token
     */
    void resetPassword(String token, String newPassword);
}
