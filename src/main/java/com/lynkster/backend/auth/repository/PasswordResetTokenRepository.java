package com.lynkster.backend.auth.repository;

import com.lynkster.backend.auth.entity.PasswordResetToken;
import com.lynkster.backend.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PasswordResetTokenRepository
        extends JpaRepository<PasswordResetToken, UUID> {

    // Find a password reset token by its token string
    Optional<PasswordResetToken> findByTokenHash(String tokenHash);

    // Deletes all expired password reset tokens from the database
    Optional<PasswordResetToken> findTopByUserOrderByCreatedAtDesc(User user);

    // Deletes all unused password reset tokens for a given user
    void deleteByUserAndUsedAtIsNull(User user);

    /**
     * Marks an unused and unexpired password reset token as used
     */
    @Modifying
    @Query("""
            UPDATE PasswordResetToken t
            SET t.usedAt = :usedAt
            WHERE t.id = :tokenId
            AND t.usedAt IS NULL
            AND t.expiresAt > :usedAt
            """)
    int consumeToken(@Param("tokenId") UUID tokenId, @Param("usedAt") Instant usedAt);
}
