package com.ticketing.service;

import com.ticketing.dto.SeatHoldRequest;
import com.ticketing.exception.SeatAlreadyBookedException;
import com.ticketing.exception.UserNotFoundException;
import com.ticketing.model.Event;
import com.ticketing.model.Seat;
import com.ticketing.model.SeatHold;
import com.ticketing.model.User;
import com.ticketing.model.Venue;
import com.ticketing.model.enums.SeatCategory;
import com.ticketing.model.enums.SeatStatus;
import com.ticketing.repository.SeatHoldRepository;
import com.ticketing.repository.SeatRepository;
import com.ticketing.repository.UserRepository;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SeatHoldServiceTest {

    @Mock
    private SeatHoldRepository seatHoldRepository;

    @Mock
    private SeatRepository seatRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private SeatHoldService seatHoldService;

    private User user;
    private Event event;
    private Seat seat1;
    private Seat seat2;

    @BeforeEach
    void setUp() {
        Venue venue = new Venue("Grand Arena", "Mumbai", "123 Main St", 500);
        venue.setId(1L);
        user = new User("Bob", "bob@example.com", "123", false);
        user.setId(2L);
        event = new Event("Rock Concert", "A concert", "Music",
                LocalDateTime.of(2026, 7, 15, 19, 0), venue, null);
        event.setId(1L);

        seat1 = new Seat("A", 1, SeatCategory.VIP, new BigDecimal("5000"), event);
        seat1.setId(1L);
        seat1.setStatus(SeatStatus.AVAILABLE);

        seat2 = new Seat("A", 2, SeatCategory.VIP, new BigDecimal("5000"), event);
        seat2.setId(2L);
        seat2.setStatus(SeatStatus.AVAILABLE);
    }

    @Test
    void holdSeats_success() {
        SeatHoldRequest request = new SeatHoldRequest(2L, 1L, Arrays.asList(1L, 2L));

        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(seatRepository.findByIdInAndEventId(Arrays.asList(1L, 2L), 1L))
                .thenReturn(Arrays.asList(seat1, seat2));
        when(seatHoldRepository.save(any(SeatHold.class)))
                .thenAnswer(inv -> {
                    SeatHold h = inv.getArgument(0);
                    h.setId(1L);
                    return h;
                });
        when(seatRepository.save(any(Seat.class))).thenAnswer(inv -> inv.getArgument(0));

        List<SeatHold> holds = seatHoldService.holdSeats(request);

        assertEquals(2, holds.size());
        verify(seatRepository, times(2)).save(any(Seat.class));
        assertEquals(SeatStatus.HELD, seat1.getStatus());
        assertEquals(SeatStatus.HELD, seat2.getStatus());
    }

    @Test
    void holdSeats_userNotFound() {
        SeatHoldRequest request = new SeatHoldRequest(99L, 1L, Arrays.asList(1L));

        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> seatHoldService.holdSeats(request));
    }

    @Test
    void holdSeats_seatNotFound() {
        SeatHoldRequest request = new SeatHoldRequest(2L, 1L, Arrays.asList(1L, 99L));

        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(seatRepository.findByIdInAndEventId(Arrays.asList(1L, 99L), 1L))
                .thenReturn(Arrays.asList(seat1));

        assertThrows(IllegalArgumentException.class, () -> seatHoldService.holdSeats(request));
    }

    @Test
    void holdSeats_seatAlreadyBooked() {
        seat1.setStatus(SeatStatus.BOOKED);
        SeatHoldRequest request = new SeatHoldRequest(2L, 1L, Arrays.asList(1L));

        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(seatRepository.findByIdInAndEventId(Arrays.asList(1L), 1L))
                .thenReturn(Arrays.asList(seat1));

        assertThrows(SeatAlreadyBookedException.class, () -> seatHoldService.holdSeats(request));
    }

    @Test
    void holdSeats_seatAlreadyHeld() {
        seat1.setStatus(SeatStatus.HELD);
        SeatHoldRequest request = new SeatHoldRequest(2L, 1L, Arrays.asList(1L));

        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(seatRepository.findByIdInAndEventId(Arrays.asList(1L), 1L))
                .thenReturn(Arrays.asList(seat1));

        assertThrows(SeatAlreadyBookedException.class, () -> seatHoldService.holdSeats(request));
    }

    @Test
    void releaseExpiredHolds_releasesSeats() {
        SeatHold expiredHold = new SeatHold(seat1, user,
                LocalDateTime.now().minusMinutes(15), LocalDateTime.now().minusMinutes(5));
        expiredHold.setId(1L);
        seat1.setStatus(SeatStatus.HELD);

        when(seatHoldRepository.findByActiveTrueAndHoldExpiryTimeBefore(any(LocalDateTime.class)))
                .thenReturn(List.of(expiredHold));
        when(seatHoldRepository.save(any(SeatHold.class))).thenAnswer(inv -> inv.getArgument(0));
        when(seatRepository.save(any(Seat.class))).thenAnswer(inv -> inv.getArgument(0));

        seatHoldService.releaseExpiredHolds();

        assertFalse(expiredHold.isActive());
        assertEquals(SeatStatus.AVAILABLE, seat1.getStatus());
    }

    @Test
    void releaseExpiredHolds_seatAlreadyBooked_doesNotRelease() {
        seat1.setStatus(SeatStatus.BOOKED);
        SeatHold expiredHold = new SeatHold(seat1, user,
                LocalDateTime.now().minusMinutes(15), LocalDateTime.now().minusMinutes(5));
        expiredHold.setId(1L);

        when(seatHoldRepository.findByActiveTrueAndHoldExpiryTimeBefore(any(LocalDateTime.class)))
                .thenReturn(List.of(expiredHold));
        when(seatHoldRepository.save(any(SeatHold.class))).thenAnswer(inv -> inv.getArgument(0));

        seatHoldService.releaseExpiredHolds();

        assertFalse(expiredHold.isActive());
        assertEquals(SeatStatus.BOOKED, seat1.getStatus());
    }

    @Test
    void deactivateHoldsForSeats_deactivates() {
        SeatHold hold = new SeatHold(seat1, user,
                LocalDateTime.now(), LocalDateTime.now().plusMinutes(10));
        hold.setId(1L);
        hold.setActive(true);

        when(seatHoldRepository.findBySeatIdAndActiveTrue(1L)).thenReturn(List.of(hold));
        when(seatHoldRepository.save(any(SeatHold.class))).thenAnswer(inv -> inv.getArgument(0));

        seatHoldService.deactivateHoldsForSeats(List.of(1L));

        assertFalse(hold.isActive());
    }

    @Test
    void getUserHoldsForEvent_returnsHolds() {
        SeatHold hold = new SeatHold(seat1, user,
                LocalDateTime.now(), LocalDateTime.now().plusMinutes(10));
        hold.setId(1L);

        when(seatHoldRepository.findByUserIdAndActiveTrueAndSeatEventId(2L, 1L))
                .thenReturn(List.of(hold));

        List<SeatHold> result = seatHoldService.getUserHoldsForEvent(2L, 1L);

        assertEquals(1, result.size());
    }

    @Test
    void releaseExpiredHolds_noExpiredHolds() {
        when(seatHoldRepository.findByActiveTrueAndHoldExpiryTimeBefore(any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());

        seatHoldService.releaseExpiredHolds();

        verify(seatRepository, never()).save(any(Seat.class));
    }
}
