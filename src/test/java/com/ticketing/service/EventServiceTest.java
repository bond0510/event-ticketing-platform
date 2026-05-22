package com.ticketing.service;

import com.ticketing.dto.EventResponse;
import com.ticketing.exception.EventNotFoundException;
import com.ticketing.model.Event;
import com.ticketing.model.Seat;
import com.ticketing.model.User;
import com.ticketing.model.Venue;
import com.ticketing.model.enums.EventStatus;
import com.ticketing.model.enums.SeatCategory;
import com.ticketing.model.enums.SeatStatus;
import com.ticketing.repository.EventRepository;
import com.ticketing.repository.SeatRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private SeatRepository seatRepository;

    @InjectMocks
    private EventService eventService;

    private Venue venue;
    private User organizer;
    private Event event;

    @BeforeEach
    void setUp() {
        venue = new Venue("Grand Arena", "Mumbai", "123 Main St", 500);
        venue.setId(1L);

        organizer = new User("Alice", "alice@example.com", "123", true);
        organizer.setId(1L);

        event = new Event("Rock Concert", "A concert", "Music",
                LocalDateTime.of(2026, 7, 15, 19, 0), venue, organizer);
        event.setId(1L);
        event.setStatus(EventStatus.PUBLISHED);
    }

    @Test
    void browseEventsByCity_returnsEvents() {
        when(eventRepository.findByCityAndStatusAndDateAfter(
                eq("Mumbai"), eq(EventStatus.PUBLISHED), any(LocalDateTime.class)))
                .thenReturn(List.of(event));
        when(seatRepository.findByEventId(1L)).thenReturn(createSeats());

        List<EventResponse> result = eventService.browseEventsByCity("Mumbai", null);

        assertEquals(1, result.size());
        assertEquals("Rock Concert", result.get(0).getName());
        assertEquals("Mumbai", result.get(0).getCity());
    }

    @Test
    void browseEventsByCity_withCategory() {
        when(eventRepository.findByCityAndCategoryAndStatusAndDateAfter(
                eq("Mumbai"), eq("Music"), eq(EventStatus.PUBLISHED), any(LocalDateTime.class)))
                .thenReturn(List.of(event));
        when(seatRepository.findByEventId(1L)).thenReturn(createSeats());

        List<EventResponse> result = eventService.browseEventsByCity("Mumbai", "Music");

        assertEquals(1, result.size());
        assertEquals("Music", result.get(0).getCategory());
    }

    @Test
    void browseEventsByCity_emptyCategory_treatedAsNull() {
        when(eventRepository.findByCityAndStatusAndDateAfter(
                eq("Mumbai"), eq(EventStatus.PUBLISHED), any(LocalDateTime.class)))
                .thenReturn(List.of(event));
        when(seatRepository.findByEventId(1L)).thenReturn(createSeats());

        List<EventResponse> result = eventService.browseEventsByCity("Mumbai", "  ");

        assertEquals(1, result.size());
    }

    @Test
    void browseEventsByCity_noEvents() {
        when(eventRepository.findByCityAndStatusAndDateAfter(
                eq("Chennai"), eq(EventStatus.PUBLISHED), any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());

        List<EventResponse> result = eventService.browseEventsByCity("Chennai", null);

        assertTrue(result.isEmpty());
    }

    @Test
    void getEvent_existingEvent() {
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(seatRepository.findByEventId(1L)).thenReturn(createSeats());

        EventResponse result = eventService.getEvent(1L);

        assertEquals(1L, result.getId());
        assertEquals("Rock Concert", result.getName());
        assertEquals(3, result.getTotalSeats());
        assertEquals(2, result.getAvailableSeats());
    }

    @Test
    void getEvent_notFound_throwsException() {
        when(eventRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EventNotFoundException.class, () -> eventService.getEvent(99L));
    }

    @Test
    void getEventEntity_existingEvent() {
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));

        Event result = eventService.getEventEntity(1L);

        assertEquals("Rock Concert", result.getName());
    }

    @Test
    void getEventEntity_notFound_throwsException() {
        when(eventRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EventNotFoundException.class, () -> eventService.getEventEntity(99L));
    }

    @Test
    void browseEventsByCity_seatCounts() {
        when(eventRepository.findByCityAndStatusAndDateAfter(
                eq("Mumbai"), eq(EventStatus.PUBLISHED), any(LocalDateTime.class)))
                .thenReturn(List.of(event));
        List<Seat> seats = createSeats();
        when(seatRepository.findByEventId(1L)).thenReturn(seats);

        List<EventResponse> result = eventService.browseEventsByCity("Mumbai", null);

        assertEquals(3, result.get(0).getTotalSeats());
        assertEquals(2, result.get(0).getAvailableSeats());
    }

    @Test
    void getEvent_venueIsNull() {
        Event eventWithNoVenue = new Event("No Venue Event", "desc", "Music",
                LocalDateTime.of(2026, 7, 15, 19, 0), null, organizer);
        eventWithNoVenue.setId(2L);
        when(eventRepository.findById(2L)).thenReturn(Optional.of(eventWithNoVenue));
        when(seatRepository.findByEventId(2L)).thenReturn(Collections.emptyList());

        EventResponse result = eventService.getEvent(2L);

        assertNull(result.getVenueName());
        assertNull(result.getCity());
    }

    private List<Seat> createSeats() {
        Seat seat1 = new Seat("A", 1, SeatCategory.VIP, new BigDecimal("5000"), event);
        seat1.setId(1L);
        seat1.setStatus(SeatStatus.AVAILABLE);

        Seat seat2 = new Seat("A", 2, SeatCategory.VIP, new BigDecimal("5000"), event);
        seat2.setId(2L);
        seat2.setStatus(SeatStatus.AVAILABLE);

        Seat seat3 = new Seat("B", 1, SeatCategory.PREMIUM, new BigDecimal("3000"), event);
        seat3.setId(3L);
        seat3.setStatus(SeatStatus.BOOKED);

        return Arrays.asList(seat1, seat2, seat3);
    }
}
