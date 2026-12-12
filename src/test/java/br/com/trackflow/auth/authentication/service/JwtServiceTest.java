
package br.com.trackflow.auth.authentication.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

class JwtServiceTest {

        private static final String SECRET = "trackflow-development-secret-key-2026-very-secure";

        private JwtService jwtService;

        @BeforeEach
        void setUp() {
                jwtService = new JwtService(SECRET, 3600);
        }

        @Test
        void shouldGenerateAccessToken() {
                String token = jwtService.generateAccessToken(
                                "diego@trackflow.com",
                                1L);

                assertThat(token).isNotBlank();
                assertThat(jwtService.isTokenValid(token)).isTrue();
        }

        @Test
        void shouldExtractUsernameFromToken() {
                String token = jwtService.generateAccessToken(
                                "diego@trackflow.com",
                                1L);

                String username = jwtService.extractUsername(token);

                assertThat(username).isEqualTo("diego@trackflow.com");
        }

        @Test
        void shouldExtractUserIdFromToken() {
                String token = jwtService.generateAccessToken(
                                "diego@trackflow.com",
                                15L);

                Long userId = jwtService.extractUserId(token);

                assertThat(userId).isEqualTo(15L);
        }

        @Test
        void shouldThrowExceptionWhenUserIdIsNull() {
                assertThatThrownBy(() -> jwtService.generateAccessToken(
                                "diego@trackflow.com",
                                null))
                                .isInstanceOf(IllegalArgumentException.class)
                                .hasMessage("O ID do usuário deve ser válido.");
        }

        @Test
        void shouldThrowExceptionWhenUserIdIsZero() {
                assertThatThrownBy(() -> jwtService.generateAccessToken(
                                "diego@trackflow.com",
                                0L))
                                .isInstanceOf(IllegalArgumentException.class)
                                .hasMessage("O ID do usuário deve ser válido.");
        }

        @Test
        void shouldThrowExceptionWhenUserIdIsNegative() {
                assertThatThrownBy(() -> jwtService.generateAccessToken(
                                "diego@trackflow.com",
                                -1L))
                                .isInstanceOf(IllegalArgumentException.class)
                                .hasMessage("O ID do usuário deve ser válido.");
        }

        @Test
        void shouldThrowExceptionWhenTokenDoesNotContainUserId() {
                String tokenWithoutUserId = generateLegacyToken();

                assertThatThrownBy(() -> jwtService.extractUserId(tokenWithoutUserId))
                                .isInstanceOf(IllegalArgumentException.class)
                                .hasMessage("O token não contém um userId válido.");
        }

        @Test
        void shouldReturnFalseWhenTokenIsInvalid() {
                assertThat(jwtService.isTokenValid("token-invalido"))
                                .isFalse();
        }

        @Test
        void shouldReturnFalseWhenTokenWasSignedWithAnotherKey() {
                JwtService anotherJwtService = new JwtService(
                                "another-trackflow-secret-key-2026-very-secure",
                                3600);

                String token = anotherJwtService.generateAccessToken(
                                "diego@trackflow.com",
                                1L);

                assertThat(jwtService.isTokenValid(token)).isFalse();
        }

        private String generateLegacyToken() {
                SecretKey key = Keys.hmacShaKeyFor(
                                SECRET.getBytes(StandardCharsets.UTF_8));

                Date issuedAt = new Date();
                Date expirationDate = new Date(
                                issuedAt.getTime() + 3600);

                return Jwts.builder()
                                .subject("diego@trackflow.com")
                                .issuedAt(issuedAt)
                                .expiration(expirationDate)
                                .signWith(key)
                                .compact();
        }
}
