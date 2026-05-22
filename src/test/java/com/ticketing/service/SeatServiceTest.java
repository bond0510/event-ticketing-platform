package com.ticketing.service;

import com.ticketing.dto.SeatLayoutResponse;
import com.ticketing.exception.EventNotFoundException;
import com.ticketing.model.Event;
import com.ticketing.model.Seat;
import com.ticketing.model.User;
import com.ticketing.model.Venue;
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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SeatServiceTest {

    @Mock
    private SeatRepository seatRepository;

    @Mock
    private EventRepository eventRepository;

    @InjectMocks
    private SeatService seatService;

    private Event event;

    @BeforeEach
    void setUp() {
        Venue venue = new Venue("Grand Arena", "Mumbai", "123 Main St", 500);
        venue.setId(1L);
        User organizer = new User("Alice", "alice@example.com", "123", true);
        organizer.setId(1L);
        event = new Event("Rock Concert", "A concert", "Music",
                LocalDateTime.of(2026, 7, 15, 19, 0), venue, organizer);
        event.setId(1L);
    }

    @Test
    void getSeatLayout_returnsSeatInfo() {
        Seat seat1 = new Seat("A", 1, SeatCategory.VIP, new BigDecimal("5000"), event);
        seat1.setId(1L);
        Seat seat2 = new Seat("B", 1, SeatCategory.STANDARD, new BigDecimal("1500"), event);
        seat2.setId(2L);

        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(seatRepository.findByEventId(1L)).thenReturn(Arrays.asList(seat1, seat2));

        SeatLayoutResponse response = seatService.getSeatLayout(1L);

        assertEquals(1L, response.getEventId());
        assertEquals("Rock Concert", response.getEventName());
        assertEquals(2, response.getSeats().size());

        SeatLayoutResponse.SeatInfo vipSeat = response.getSeats().get(0);
        assertEquals("A1", vipSeat.getLabel());
        assertEquals(SeatCategory.VIP, vipSeat.getCategory());
        assertEquals(new BigDecimal("5000"), vipSeat.getPrice());
        assertEquals(SeatStatus.AVAILABLE, vipSeat.getStatus());
    }

    @Test
    void getSeatLayout_eventNotFound() {
        when(eventRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EventNotFoundException.class, () -> seatService.getSeatLayout(99L));
    }

    @Test
    void getSeatLayout_seatDetailsCorrect() {
        Seat seat = new Seat("C", 3, SeatCategory.ECONOMY, new BigDecimal("800"), event);
        seat.setId(5L);
        seat.setStatus(SeatStatus.HELD);

        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(seatRepository.findByEventId(1L)).thenReturn(Arrays.asList(seat));

        SeatLayoutResponse response = seatService.getSeatLayout(1L);

        SeatLayoutResponse.SeatInfo seatInfo = response.getSeats().get(0);
        assertEquals(5L, seatInfo.getSeatId());
        assertEquals("C", seatInfo.getRow());
        assertEquals(3, seatInfo.getNumber());
        assertEquals(SeatStatus.HELD, seatInfo.getStatus());
    }
}
