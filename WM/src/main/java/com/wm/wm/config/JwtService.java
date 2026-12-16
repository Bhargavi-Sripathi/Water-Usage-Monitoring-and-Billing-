package com.wm.wm.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {

    // Secret key used to create and verify JWT tokens
    private static final String SECRET_KEY =
            "WaterMasterSecretKeyForJwtAuthentication2026VerySecure";

    // Token validity: 24 hours
    private static final long EXPIRATION_TIME =
            1000 * 60 * 60 * 24;

    private final SecretKey key =
            Keys.hmacShaKeyFor(
                    SECRET_KEY.getBytes(StandardCharsets.UTF_8)
            );


    // =====================================================
    // GENERATE TOKEN
    // =====================================================

    public String generateToken(
            Long userId,
            String email,
            String role,
            Long communityId
    ) {

        return Jwts.builder()

                .subject(String.valueOf(userId))

                .claim("email", email)

                .claim("role", role)

                .claim("communityId", communityId)

                .issuedAt(new Date())

                .expiration(
                        new Date(
                                System.currentTimeMillis()
                                        + EXPIRATION_TIME
                        )
                )

                .signWith(key)

                .compact();
    }


    // =====================================================
    // EXTRACT USER ID
    // =====================================================

    public Long extractUserId(String token) {

        Claims claims = extractAllClaims(token);

        return Long.valueOf(
                claims.getSubject()
        );
    }


    // =====================================================
    // EXTRACT EMAIL
    // =====================================================

    public String extractEmail(String token) {

        Claims claims = extractAllClaims(token);

        return claims.get("email", String.class);
    }


    // =====================================================
    // EXTRACT ROLE
    // =====================================================

    public String extractRole(String token) {

        Claims claims = extractAllClaims(token);

        return claims.get("role", String.class);
    }


    // =====================================================
    // EXTRACT COMMUNITY ID
    // =====================================================

    public Long extractCommunityId(String token) {

        Claims claims = extractAllClaims(token);

        return claims.get(
                "communityId",
                Long.class
        );
    }


    // =====================================================
    // VALIDATE TOKEN
    // =====================================================

    public boolean isTokenValid(String token) {

        try {

            Claims claims =
                    extractAllClaims(token);

            return claims.getExpiration()
                    .after(new Date());

        } catch (Exception e) {

            return false;
        }
    }


    // =====================================================
    // EXTRACT ALL CLAIMS
    // =====================================================

    private Claims extractAllClaims(String token) {

        return Jwts.parser()

                .verifyWith(key)

                .build()

                .parseSignedClaims(token)

                .getPayload();
    }
}