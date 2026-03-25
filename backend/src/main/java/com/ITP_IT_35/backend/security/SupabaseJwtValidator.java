package com.ITP_IT_35.backend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Optional;

/**
 * Validates a Supabase JWT using the project's JWT secret (HS256).
 * The secret is the raw Base64-encoded string from Supabase Dashboard → API → JWT Secret.
 */
@Slf4j
@Component
public class SupabaseJwtValidator {

    private final SecretKey signingKey;

    public SupabaseJwtValidator(@Value("${supabase.jwt-secret}") String jwtSecret) {
        // Supabase gives the secret as a Base64 string — decode to raw bytes
        byte[] keyBytes = Base64.getDecoder().decode(jwtSecret);
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Validates the token and returns claims if valid; empty if invalid/expired.
     */
    public Optional<Claims> validateToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(signingKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            return Optional.of(claims);
        } catch (ExpiredJwtException ex) {
            log.debug("JWT expired: {}", ex.getMessage());
        } catch (JwtException ex) {
            log.debug("JWT invalid: {}", ex.getMessage());
        } catch (Exception ex) {
            log.debug("JWT validation error: {}", ex.getMessage());
        }
        return Optional.empty();
    }

    /** Extracts the subject (Supabase user UUID) from a token without full validation. */
    public Optional<String> extractSubject(String token) {
        return validateToken(token).map(Claims::getSubject);
    }
}
