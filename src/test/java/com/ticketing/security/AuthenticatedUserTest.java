package com.ticketing.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthenticatedUserTest {

    @Test
    void constructor_setsAllFields() {
        AuthenticatedUser user = new AuthenticatedUser(1L, "test@example.com", "ROLE_CUSTOMER");
        assertEquals(1L, user.getUserId());
        assertEquals("test@example.com", user.getEmail());
        assertEquals("ROLE_CUSTOMER", user.getRole());
    }

    @Test
    void getters_returnCorrectValues() {
        AuthenticatedUser user = new AuthenticatedUser(42L, "admin@test.com", "ROLE_ORGANIZER");
        assertEquals(42L, user.getUserId());
        assertEquals("admin@test.com", user.getEmail());
        assertEquals("ROLE_ORGANIZER", user.getRole());
    }
}
