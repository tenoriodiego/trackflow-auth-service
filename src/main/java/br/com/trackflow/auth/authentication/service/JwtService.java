
package br.com.trackflow.auth.authentication.service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import br.com.trackflow.auth.user.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    private final Key signingKey;
    private final long expirationMillis;

    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration:3600000}") long expirationMillis) {

        if (expirationMillis <= 0) {
            throw new IllegalArgumentException(
                    "A duração do access token deve ser positiva.");
        }

        this.signingKey = Keys.hmacShaKeyFor(
                secret.getBytes(StandardCharsets.UTF_8));

        this.expirationMillis = expirationMillis;
    }

    public String generateAccessToken(String username, Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException(
                    "O ID do usuário deve ser válido.");
        }

        Date issuedAt = new Date();
        Date expirationDate = new Date(
                issuedAt.getTime() + expirationMillis);

        return Jwts.builder()
                .subject(username)
                .claim("userId", userId)
                .issuedAt(issuedAt)
                .expiration(expirationDate)
                .signWith(signingKey)
                .compact();
    }

    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    public Long extractUserId(String token) {
        Claims claims = extractAllClaims(token);

        Object userIdClaim = claims.get("userId");

        if (!(userIdClaim instanceof Number userId)) {
            throw new IllegalArgumentException(
                    "O token não contém um userId válido.");
        }

        long id = userId.longValue();

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "O token contém um userId inválido.");
        }

        return id;
    }

    public boolean isTokenValid(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }

        try {
            extractAllClaims(token);
            return true;
        } catch (io.jsonwebtoken.JwtException
                | IllegalArgumentException exception) {
            return false;
        }
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith((javax.crypto.SecretKey) signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
