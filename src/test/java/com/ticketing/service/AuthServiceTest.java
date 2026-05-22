package com.ticketing.service;

import com.ticketing.dto.AuthResponse;
import com.ticketing.dto.LoginRequest;
import com.ticketing.dto.RegisterRequest;
import com.ticketing.model.User;
import com.ticketing.repository.UserRepository;
import com.ticketing.security.JwtTokenProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private AuthService authService;

    @Test
    void register_success() {
        RegisterRequest request = new RegisterRequest(
                "Test User", "test@example.com", "password123", "1234567890", false);

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");

        User savedUser = new User("Test User", "test@example.com", "1234567890", false);
        savedUser.setId(10L);
        savedUser.setPassword("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        when(jwtTokenProvider.generateToken(10L, "test@example.com", "ROLE_CUSTOMER"))
                .thenReturn("jwt-token");

        AuthResponse response = authService.register(request);

        assertEquals("jwt-token", response.getToken());
        assertEquals(10L, response.getUserId());
        assertEquals("test@example.com", response.getEmail());
        assertEquals("ROLE_CUSTOMER", response.getRole());
    }

    @Test
    void register_emailAlreadyExists_throwsException() {
        RegisterRequest request = new RegisterRequest(
                "Test", "existing@example.com", "pass123", null, false);

        when(userRepository.findByEmail("existing@example.com"))
                .thenReturn(Optional.of(new User()));

        assertThrows(IllegalArgumentException.class, () -> authService.register(request));
    }

    @Test
    void register_organizer_returnsOrganizerRole() {
        RegisterRequest request = new RegisterRequest(
                "Organizer", "org@example.com", "pass123", "9999999999", true);

        when(userRepository.findByEmail("org@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("pass123")).thenReturn("encoded");

        User savedUser = new User("Organizer", "org@example.com", "9999999999", true);
        savedUser.setId(5L);
        savedUser.setPassword("encoded");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        when(jwtTokenProvider.generateToken(5L, "org@example.com", "ROLE_ORGANIZER"))
                .thenReturn("organizer-token");

        AuthResponse response = authService.register(request);
        assertEquals("ROLE_ORGANIZER", response.getRole());
    }

    @Test
    void login_success() {
        LoginRequest request = new LoginRequest("bob@example.com", "password123");

        User user = new User("Bob", "bob@example.com", "1234567890", false);
        user.setId(2L);
        user.setPassword("encodedPassword");

        when(userRepository.findByEmail("bob@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "encodedPassword")).thenReturn(true);
        when(jwtTokenProvider.generateToken(2L, "bob@example.com", "ROLE_CUSTOMER"))
                .thenReturn("login-token");

        AuthResponse response = authService.login(request);
        assertEquals("login-token", response.getToken());
        assertEquals(2L, response.getUserId());
    }

    @Test
    void login_userNotFound_throwsException() {
        LoginRequest request = new LoginRequest("notfound@example.com", "pass");

        when(userRepository.findByEmail("notfound@example.com")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> authService.login(request));
    }

    @Test
    void login_wrongPassword_throwsException() {
        LoginRequest request = new LoginRequest("bob@example.com", "wrongpass");

        User user = new User("Bob", "bob@example.com", "1234567890", false);
        user.setId(2L);
        user.setPassword("encodedPassword");

        when(userRepository.findByEmail("bob@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongpass", "encodedPassword")).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> authService.login(request));
    }
}
