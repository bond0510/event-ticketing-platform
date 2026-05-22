package com.ticketing.controller;

import com.ticketing.dto.EventResponse;
import com.ticketing.exception.EventNotFoundException;
import com.ticketing.model.Offer;
import com.ticketing.model.enums.EventStatus;
import com.ticketing.security.JwtAuthenticationFilter;
import com.ticketing.security.JwtTokenProvider;
import com.ticketing.service.EventService;
import com.ticketing.service.OfferService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EventController.class)
@Import({com.ticketing.security.SecurityConfig.class, JwtAuthenticationFilter.class, JwtTokenProvider.class})
class EventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EventService eventService;

    @MockBean
    private OfferService offerService;

    @Test
    void browseEvents_returnsEventList() throws Exception {
        EventResponse resp = new EventResponse();
        resp.setId(1L);
        resp.setName("Rock Concert");
        resp.setCity("Mumbai");
        resp.setCategory("Music");
        resp.setEventDate(LocalDateTime.of(2026, 7, 15, 19, 0));
        resp.setStatus(EventStatus.PUBLISHED);
        resp.setTotalSeats(20);
        resp.setAvailableSeats(18);

        when(eventService.browseEventsByCity("Mumbai", null))
                .thenReturn(List.of(resp));

        mockMvc.perform(get("/api/events").param("city", "Mumbai"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Rock Concert"))
                .andExpect(jsonPath("$[0].city").value("Mumbai"))
                .andExpect(jsonPath("$[0].availableSeats").value(18));
    }

    @Test
    void browseEvents_withCategory() throws Exception {
        when(eventService.browseEventsByCity("Mumbai", "Music"))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/events")
                        .param("city", "Mumbai")
                        .param("category", "Music"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void browseEvents_missingCity_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/events"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getEvent_success() throws Exception {
        EventResponse resp = new EventResponse();
        resp.setId(1L);
        resp.setName("Rock Concert");

        when(eventService.getEvent(1L)).thenReturn(resp);

        mockMvc.perform(get("/api/events/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Rock Concert"));
    }

    @Test
    void getEvent_notFound() throws Exception {
        when(eventService.getEvent(99L)).thenThrow(new EventNotFoundException(99L));

        mockMvc.perform(get("/api/events/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getActiveOffers_success() throws Exception {
        Offer offer = new Offer();
        offer.setId(1L);
        offer.setCode("EARLY20");
        offer.setDescription("20% off");
        offer.setDiscountPercent(new BigDecimal("20"));

        when(offerService.getActiveOffers(1L)).thenReturn(List.of(offer));

        mockMvc.perform(get("/api/events/1/offers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code").value("EARLY20"));
    }
}
