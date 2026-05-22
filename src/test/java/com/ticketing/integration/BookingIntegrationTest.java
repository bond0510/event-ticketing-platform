package com.ticketing.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ticketing.dto.BookingRequest;
import com.ticketing.dto.SeatHoldRequest;
import com.ticketing.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BookingIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    private String customerToken;
    private String organizerToken;

    @BeforeEach
    void setUp() {
        customerToken = jwtTokenProvider.generateToken(2L, "bob@example.com", "ROLE_CUSTOMER");
        organizerToken = jwtTokenProvider.generateToken(1L, "alice@example.com", "ROLE_ORGANIZER");
    }

    @Test
    void fullBookingFlow_browseHoldBookConfirm() throws Exception {
        // Step 1: Browse events in Mumbai (public - no auth needed)
        mockMvc.perform(get("/api/events").param("city", "Mumbai"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Rock Concert 2026"))
                .andExpect(jsonPath("$[0].city").value("Mumbai"));

        // Step 2: View seat layout (public)
        mockMvc.perform(get("/api/events/1/seats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eventName").value("Rock Concert 2026"))
                .andExpect(jsonPath("$.seats").isArray());

        // Step 3: Hold seats (authenticated)
        SeatHoldRequest holdRequest = new SeatHoldRequest(2L, 1L, Arrays.asList(1L, 2L));
        mockMvc.perform(post("/api/seats/hold")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(holdRequest)))
                .andExpect(status().isOk());

        // Step 4: Book tickets with offer (authenticated)
        BookingRequest bookingRequest = new BookingRequest(2L, 1L, Arrays.asList(1L, 2L), "EARLY20");
        mockMvc.perform(post("/api/bookings")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookingRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.eventName").value("Rock Concert 2026"))
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.seatLabels[0]").value("A1"))
                .andExpect(jsonPath("$.seatLabels[1]").value("A2"))
                .andExpect(jsonPath("$.offerCode").value("EARLY20"));

        // Step 5: View booking (authenticated)
        mockMvc.perform(get("/api/bookings/1")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bookingId").value(1))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));

        // Step 6: Cancel booking (authenticated)
        mockMvc.perform(post("/api/bookings/1/cancel")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void browseEvents_byCategory() throws Exception {
        mockMvc.perform(get("/api/events")
                        .param("city", "Bangalore")
                        .param("category", "Technology"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Tech Conference 2026"));
    }

    @Test
    void viewOffers() throws Exception {
        mockMvc.perform(get("/api/events/1/offers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void bookTickets_doubleBookingPrevented() throws Exception {
        String bobToken = jwtTokenProvider.generateToken(2L, "bob@example.com", "ROLE_CUSTOMER");
        String carolToken = jwtTokenProvider.generateToken(3L, "carol@example.com", "ROLE_CUSTOMER");

        BookingRequest request1 = new BookingRequest(2L, 1L, Arrays.asList(6L), null);
        mockMvc.perform(post("/api/bookings")
                        .header("Authorization", "Bearer " + bobToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request1)))
                .andExpect(status().isCreated());

        BookingRequest request2 = new BookingRequest(3L, 1L, Arrays.asList(6L), null);
        mockMvc.perform(post("/api/bookings")
                        .header("Authorization", "Bearer " + carolToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request2)))
                .andExpect(status().isConflict());
    }

    @Test
    void getUserBookings() throws Exception {
        String carolToken = jwtTokenProvider.generateToken(3L, "carol@example.com", "ROLE_CUSTOMER");

        BookingRequest request = new BookingRequest(3L, 1L, Arrays.asList(11L), null);
        mockMvc.perform(post("/api/bookings")
                        .header("Authorization", "Bearer " + carolToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/bookings").param("userId", "3")
                        .header("Authorization", "Bearer " + carolToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void protectedEndpoint_returns401_withoutAuth() throws Exception {
        BookingRequest request = new BookingRequest(2L, 1L, Arrays.asList(1L), null);
        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void authFlow_registerAndLogin() throws Exception {
        // Register new user
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Dave\",\"email\":\"dave@example.com\",\"password\":\"password123\",\"phone\":\"1234567890\",\"organizer\":false}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.email").value("dave@example.com"))
                .andExpect(jsonPath("$.role").value("ROLE_CUSTOMER"));

        // Login with existing user
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"bob@example.com\",\"password\":\"password123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.email").value("bob@example.com"));
    }
}
