package com.lynkster.backend.auth.repository;

import com.lynkster.backend.auth.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {

    /**
     * Finds all non-revoked refresh tokens belonging to a user
     */
    List<RefreshToken> findAllByUser_IdAndRevokedFalse(UUID userId);
}
