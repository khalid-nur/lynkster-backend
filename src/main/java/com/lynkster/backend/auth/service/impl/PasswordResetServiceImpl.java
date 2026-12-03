package com.lynkster.backend.auth.service.impl;

import com.lynkster.backend.auth.dto.event.PasswordResetEvent;
import com.lynkster.backend.auth.entity.PasswordResetToken;
import com.lynkster.backend.auth.repository.PasswordResetTokenRepository;
import com.lynkster.backend.auth.service.PasswordResetService;
import com.lynkster.backend.auth.service.RefreshTokenService;
import com.lynkster.backend.common.exception.PasswordResetException;
import com.lynkster.backend.common.util.VerificationTokenGenerator;
import com.lynkster.backend.user.entity.User;
import com.lynkster.backend.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PasswordResetServiceImpl implements PasswordResetService {

    private final PasswordResetTokenRepository tokenRepository;
    private final VerificationTokenGenerator tokenGenerator;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;

    @Value("${app.email.password-reset.token-expiration-minutes}")
    private long tokenExpirationMinutes;

    @Value("${app.email.password-reset.resend-cooldown-seconds}")
    private long resendCooldownSeconds;

    /**
     * Processes a password reset request for the provided email
     */
    @Override
    @Transactional
    public void forgotPassword(String email) {

        // Find the user by email
        Optional<User> optionalUser = userRepository.findByEmail(email);

        // Return if the user does not exist
        if (optionalUser.isEmpty()) {
            return;
        }

        User user = optionalUser.get();

        // Return if the user's email is not verified
        if (!user.isEmailVerified()) {
            return;
        }

        // Retrieve the most recent password reset token
        Optional<PasswordResetToken> latestToken =
                tokenRepository.findTopByUserOrderByCreatedAtDesc(user);

        // Return if the request cooldown has not passed
        if (latestToken.isPresent()) {

            Instant cooldownEndsAt = latestToken.get()
                    .getCreatedAt()
                    .plus(Duration.ofSeconds(resendCooldownSeconds));

            if (Instant.now().isBefore(cooldownEndsAt)) {
                return;
            }
        }

        // Invalidate previous unused password reset tokens
        tokenRepository.deleteByUserAndUsedAtIsNull(user);
        tokenRepository.flush();

        // Generate and hash the password reset token
        String rawToken = tokenGenerator.generateToken();
        String hashedToken = tokenGenerator.hashToken(rawToken);

        // Build the password reset token
        Instant now = Instant.now();

        PasswordResetToken passwordResetToken = PasswordResetToken.builder()
                .tokenHash(hashedToken)
                .user(user)
                .createdAt(now)
                .expiresAt(now.plus(Duration.ofMinutes(tokenExpirationMinutes)))
                .build();

        // Save the password reset token
        tokenRepository.save(passwordResetToken);

        // Publish the password reset event
        eventPublisher.publishEvent(new PasswordResetEvent(user.getEmail(), rawToken));
    }

    /**
     * Resets the user's password using a valid password reset token
     */
    @Override
    @Transactional
    public void resetPassword(String token, String newPassword) {

        // Hash the received password reset token
        String hashedToken = tokenGenerator.hashToken(token);

        // Find the password reset token
        PasswordResetToken passwordResetToken = tokenRepository.findByTokenHash(hashedToken)
                .orElseThrow(() -> new PasswordResetException("Invalid password reset token"));

        // Check if the password reset token has already been used
        if (passwordResetToken.getUsedAt() != null) {
            throw new PasswordResetException("Password reset token has already been used");
        }

        // Check if the password reset token has expired
        if (!passwordResetToken.getExpiresAt().isAfter(Instant.now())) {
            throw new PasswordResetException("Password reset token has expired");
        }

        // Retrieve the user associated with the password reset token
        User user = passwordResetToken.getUser();

        // Check if the user's email is verified
        if (!user.isEmailVerified()) {
            throw new PasswordResetException("Invalid password reset token");
        }

        // Atomically consume the password reset token
        Instant now = Instant.now();

        int updatedRows = tokenRepository.consumeToken(passwordResetToken.getId(), now);

        // Check if the token was successfully consumed
        if (updatedRows != 1) {
            throw new PasswordResetException("Invalid password reset token");
        }

        // Synchronize the managed token with the database update
        passwordResetToken.setUsedAt(now);

        // Hash the new password
        String encodedPassword = passwordEncoder.encode(newPassword);

        // Update the user's password
        user.setPassword(encodedPassword);

        // Invalidate other unused password reset tokens
        tokenRepository.deleteByUserAndUsedAtIsNull(user);

        // Revoke all user refresh tokens
        refreshTokenService.revokeAllUserTokens(user.getId());
    }
}