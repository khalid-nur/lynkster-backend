package com.lynkster.backend.auth.dto.event;

import com.lynkster.backend.email.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class PasswordResetEventListener {

    private final EmailService emailService;

    /**
     * Sends a password reset email after the token is committed to the database
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handlePasswordReset(PasswordResetEvent event) {

        try {
            emailService.sendPasswordResetEmail(event.email(), event.passwordResetToken());

        } catch (Exception ex) {
            log.error("Failed to send password reset email");
        }
    }
}
