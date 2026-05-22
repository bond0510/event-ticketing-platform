package com.ticketing.security;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider(
                "DefaultSecretKeyForDevelopmentPurposesOnly2026!", 3600000L);
    }

    @Test
    void generateToken_createsValidToken() {
        String token = jwtTokenProvider.generateToken(1L, "test@example.com", "ROLE_CUSTOMER");
        assertNotNull(token);
        assertTrue(jwtTokenProvider.validateToken(token));
    }

    @Test
    void getEmail_returnsCorrectEmail() {
        String token = jwtTokenProvider.generateToken(1L, "test@example.com", "ROLE_CUSTOMER");
        assertEquals("test@example.com", jwtTokenProvider.getEmail(token));
    }

    @Test
    void getUserId_returnsCorrectUserId() {
        String token = jwtTokenProvider.generateToken(42L, "test@example.com", "ROLE_CUSTOMER");
        assertEquals(42L, jwtTokenProvider.getUserId(token));
    }

    @Test
    void getRole_returnsCorrectRole() {
        String token = jwtTokenProvider.generateToken(1L, "test@example.com", "ROLE_ORGANIZER");
        assertEquals("ROLE_ORGANIZER", jwtTokenProvider.getRole(token));
    }

    @Test
    void getClaims_returnsAllClaims() {
        String token = jwtTokenProvider.generateToken(5L, "admin@test.com", "ROLE_CUSTOMER");
        Claims claims = jwtTokenProvider.getClaims(token);
        assertEquals("admin@test.com", claims.getSubject());
        assertEquals(5L, claims.get("userId", Long.class));
        assertEquals("ROLE_CUSTOMER", claims.get("role", String.class));
        assertNotNull(claims.getIssuedAt());
        assertNotNull(claims.getExpiration());
    }

    @Test
    void validateToken_returnsFalseForInvalidToken() {
        assertFalse(jwtTokenProvider.validateToken("invalid.token.here"));
    }

    @Test
    void validateToken_returnsFalseForNull() {
        assertFalse(jwtTokenProvider.validateToken(null));
    }

    @Test
    void validateToken_returnsFalseForExpiredToken() {
        JwtTokenProvider shortLived = new JwtTokenProvider(
                "DefaultSecretKeyForDevelopmentPurposesOnly2026!", -1000L);
        String token = shortLived.generateToken(1L, "test@example.com", "ROLE_CUSTOMER");
        assertFalse(jwtTokenProvider.validateToken(token));
    }

    @Test
    void validateToken_returnsFalseForWrongSigningKey() {
        JwtTokenProvider other = new JwtTokenProvider(
                "AnotherSecretKeyForTestingPurposesOnly2026!!", 3600000L);
        String token = other.generateToken(1L, "test@example.com", "ROLE_CUSTOMER");
        assertFalse(jwtTokenProvider.validateToken(token));
    }
}
