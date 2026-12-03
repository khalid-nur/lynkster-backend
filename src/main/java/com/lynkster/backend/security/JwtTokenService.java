package com.lynkster.backend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
public class JwtTokenService {

    private static final String TOKEN_TYPE_CLAIM = "type";
    private static final String ACCESS_TOKEN_TYPE = "access";
    private static final String REFRESH_TOKEN_TYPE = "refresh";

    @Value("${auth.token.jwtSecret}")
    private String jwtSecret;

    @Value("${auth.token.accessExpirationInMils}")
    private long accessExpirationMs;

    @Value("${auth.token.refreshExpirationInMils}")
    private long refreshExpirationMs;

    /**
     * Generates a JWT access token for the authenticated user
     */
    public String generateToken(AuthUserDetails userDetails) {

        // Use the user's UUID as the JWT subject
        String userId = userDetails.getId().toString();

        // Add the user's authorities to the token
        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        // Add the roles and token type to the claims
        Map<String, Object> claims = Map.of("roles", roles, TOKEN_TYPE_CLAIM, ACCESS_TOKEN_TYPE);

        return buildToken(userId, accessExpirationMs, claims);
    }

    /**
     * Generates a JWT refresh token for the authenticated user
     */
    public String generateRefreshToken(UUID userId, UUID tokenId) {

        // Add the token identifier and type to the claims
        Map<String, Object> claims = Map.of(
                "jti", tokenId.toString(),
                TOKEN_TYPE_CLAIM, REFRESH_TOKEN_TYPE
        );

        return buildToken(userId.toString(), refreshExpirationMs, claims);
    }

    /**
     * Validates the access token and extracts the user's UUID
     */
    public UUID getUserIdFromToken(String token) {

        // Parse and validate the JWT
        Claims claims = parseClaims(token);

        // Ensure the token is an access token
        String tokenType = claims.get(TOKEN_TYPE_CLAIM, String.class);

        if (!ACCESS_TOKEN_TYPE.equals(tokenType)) {
            throw new JwtException("Invalid access token type");
        }

        // Ensure the required claims are present
        if (claims.getSubject() == null || claims.getExpiration() == null) {
            throw new JwtException("Missing required access token claims");
        }

        return UUID.fromString(claims.getSubject());
    }

    /**
     * Validates the refresh token and returns its claims
     */
    public Claims validateRefreshToken(String token) {

        // Parse and validate the JWT
        Claims claims = parseClaims(token);

        // Ensure the token is a refresh token
        String tokenType = claims.get(TOKEN_TYPE_CLAIM, String.class);

        if (!REFRESH_TOKEN_TYPE.equals(tokenType)) {
            throw new JwtException("Invalid refresh token type");
        }

        // Ensure the required claims are present
        if (claims.getSubject() == null ||
                claims.getId() == null ||
                claims.getExpiration() == null) {
            throw new JwtException("Missing required refresh token claims");
        }

        return claims;
    }

    /**
     * Extracts the refresh token UUID from validated claims
     */
    public UUID getRefreshTokenId(Claims claims) {

        return UUID.fromString(claims.getId());
    }

    /**
     * Extracts the user's UUID from validated refresh token claims
     */
    public UUID getRefreshTokenUserId(Claims claims) {

        return UUID.fromString(claims.getSubject());
    }

    /**
     * Extracts the expiration time from validated refresh token claims
     */
    public Instant getRefreshTokenExpiration(Claims claims) {

        return claims.getExpiration().toInstant();
    }

    /**
     * Validates the JWT signature and time-based claims
     */
    public boolean validateToken(String token) {

        try {
            parseClaims(token);
            return true;

        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Extracts the JWT token from the Authorization header
     */
    public String extractTokenFromRequest(HttpServletRequest request) {

        String bearerToken = request.getHeader("Authorization");

        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }

        return null;
    }

    /**
     * Validates the JWT and returns its claims
     */
    private Claims parseClaims(String token) {

        return Jwts.parserBuilder()
                .setSigningKey(key())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * Builds a signed JWT with the provided subject and claims
     */
    private String buildToken(
            String subject,
            long expirationMs,
            Map<String, Object> claims
    ) {

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationMs))
                .signWith(key(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Creates the JWT signing key from the configured secret
     */
    private Key key() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
    }
}

