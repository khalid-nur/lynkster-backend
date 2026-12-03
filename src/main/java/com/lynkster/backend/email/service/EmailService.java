package com.lynkster.backend.email.service;

public interface EmailService {

    /**
     * Sends an email containing a verification link to the user
     */
    void sendVerificationEmail(String recipientEmail, String verificationToken);

    /**
     * Sends an email containing a password reset link to the user
     */
    void sendPasswordResetEmail(String recipientEmail, String passwordResetToken);


}

