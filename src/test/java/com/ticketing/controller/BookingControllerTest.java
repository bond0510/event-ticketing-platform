package com.ticketing.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ticketing.dto.BookingRequest;
import com.ticketing.dto.BookingResponse;
import com.ticketing.exception.SeatAlreadyBookedException;
import com.ticketing.model.enums.BookingStatus;
import com.ticketing.security.JwtAuthenticationFilter;
import com.ticketing.security.JwtTokenProvider;
import com.ticketing.service.BookingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookingController.class)
@Import({com.ticketing.security.SecurityConfig.class, JwtAuthenticationFilter.class, JwtTokenProvider.class})
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BookingService bookingService;

    private BookingResponse createBookingResponse() {
        BookingResponse resp = new BookingResponse();
        resp.setBookingId(1L);
        resp.setEventName("Rock Concert");
        resp.setVenueName("Grand Arena");
        resp.setEventDate(LocalDateTime.of(2026, 7, 15, 19, 0));
        resp.setSeatLabels(Arrays.asList("A1", "A2"));
        resp.setTotalAmount(new BigDecimal("10000"));
        resp.setDiscountAmount(BigDecimal.ZERO);
        resp.setFinalAmount(new BigDecimal("10000"));
        resp.setStatus(BookingStatus.CONFIRMED);
        resp.setBookingTime(LocalDateTime.now());
        return resp;
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void bookTickets_success() throws Exception {
        BookingRequest request = new BookingRequest(2L, 1L, Arrays.asList(1L, 2L), null);
        when(bookingService.bookTickets(any(BookingRequest.class)))
                .thenReturn(createBookingResponse());

        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.bookingId").value(1))
                .andExpect(jsonPath("$.eventName").value("Rock Concert"))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void bookTickets_conflict() throws Exception {
        BookingRequest request = new BookingRequest(2L, 1L, Arrays.asList(1L), null);
        when(bookingService.bookTickets(any(BookingRequest.class)))
                .thenThrow(new SeatAlreadyBookedException("Seat A1 is already booked"));

        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void getBooking_success() throws Exception {
        when(bookingService.getBooking(1L)).thenReturn(createBookingResponse());

        mockMvc.perform(get("/api/bookings/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bookingId").value(1));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void cancelBooking_success() throws Exception {
        BookingResponse resp = createBookingResponse();
        resp.setStatus(BookingStatus.CANCELLED);
        when(bookingService.cancelBooking(1L)).thenReturn(resp);

        mockMvc.perform(post("/api/bookings/1/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void getUserBookings_success() throws Exception {
        when(bookingService.getUserBookings(2L)).thenReturn(List.of(createBookingResponse()));

        mockMvc.perform(get("/api/bookings").param("userId", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].bookingId").value(1));
    }

    @Test
    void bookTickets_unauthenticated_returns401() throws Exception {
        BookingRequest request = new BookingRequest(2L, 1L, Arrays.asList(1L, 2L), null);

        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }
}
