package com.ticketing.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ticketing.dto.SeatHoldRequest;
import com.ticketing.dto.SeatLayoutResponse;
import com.ticketing.exception.EventNotFoundException;
import com.ticketing.exception.SeatAlreadyBookedException;
import com.ticketing.model.SeatHold;
import com.ticketing.model.enums.SeatCategory;
import com.ticketing.model.enums.SeatStatus;
import com.ticketing.security.JwtAuthenticationFilter;
import com.ticketing.security.JwtTokenProvider;
import com.ticketing.service.SeatHoldService;
import com.ticketing.service.SeatService;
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

@WebMvcTest(SeatController.class)
@Import({com.ticketing.security.SecurityConfig.class, JwtAuthenticationFilter.class, JwtTokenProvider.class})
class SeatControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SeatService seatService;

    @MockBean
    private SeatHoldService seatHoldService;

    @Test
    void getSeatLayout_success() throws Exception {
        SeatLayoutResponse.SeatInfo seatInfo = new SeatLayoutResponse.SeatInfo(
                1L, "A1", "A", 1, SeatCategory.VIP, new BigDecimal("5000"), SeatStatus.AVAILABLE);

        SeatLayoutResponse response = new SeatLayoutResponse();
        response.setEventId(1L);
        response.setEventName("Rock Concert");
        response.setSeats(List.of(seatInfo));

        when(seatService.getSeatLayout(1L)).thenReturn(response);

        mockMvc.perform(get("/api/events/1/seats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eventName").value("Rock Concert"))
                .andExpect(jsonPath("$.seats[0].label").value("A1"))
                .andExpect(jsonPath("$.seats[0].category").value("VIP"));
    }

    @Test
    void getSeatLayout_eventNotFound() throws Exception {
        when(seatService.getSeatLayout(99L)).thenThrow(new EventNotFoundException(99L));

        mockMvc.perform(get("/api/events/99/seats"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void holdSeats_success() throws Exception {
        SeatHoldRequest request = new SeatHoldRequest(2L, 1L, Arrays.asList(1L, 2L));

        SeatHold hold = new SeatHold();
        hold.setId(1L);
        hold.setHoldStartTime(LocalDateTime.now());
        hold.setHoldExpiryTime(LocalDateTime.now().plusMinutes(10));

        when(seatHoldService.holdSeats(any(SeatHoldRequest.class)))
                .thenReturn(List.of(hold));

        mockMvc.perform(post("/api/seats/hold")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void holdSeats_seatAlreadyBooked() throws Exception {
        SeatHoldRequest request = new SeatHoldRequest(2L, 1L, Arrays.asList(1L));

        when(seatHoldService.holdSeats(any(SeatHoldRequest.class)))
                .thenThrow(new SeatAlreadyBookedException("Seat A1 is not available"));

        mockMvc.perform(post("/api/seats/hold")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    void holdSeats_unauthenticated_returns401() throws Exception {
        SeatHoldRequest request = new SeatHoldRequest(2L, 1L, Arrays.asList(1L, 2L));

        mockMvc.perform(post("/api/seats/hold")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }
}
