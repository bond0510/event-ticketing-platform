package com.ticketing.service;

import com.ticketing.dto.BookingRequest;
import com.ticketing.dto.BookingResponse;
import com.ticketing.exception.EventNotFoundException;
import com.ticketing.exception.SeatAlreadyBookedException;
import com.ticketing.exception.SeatHoldExpiredException;
import com.ticketing.exception.UserNotFoundException;
import com.ticketing.model.Booking;
import com.ticketing.model.Event;
import com.ticketing.model.Seat;
import com.ticketing.model.SeatHold;
import com.ticketing.model.User;
import com.ticketing.model.Venue;
import com.ticketing.model.enums.BookingStatus;
import com.ticketing.model.enums.SeatCategory;
import com.ticketing.model.enums.SeatStatus;
import com.ticketing.repository.BookingRepository;
import com.ticketing.repository.EventRepository;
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
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private SeatRepository seatRepository;
    @Mock
    private EventRepository eventRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private OfferService offerService;
    @Mock
    private SeatHoldService seatHoldService;

    @InjectMocks
    private BookingService bookingService;

    private User user;
    private Event event;
    private Venue venue;
    private Seat seat1;
    private Seat seat2;

    @BeforeEach
    void setUp() {
        venue = new Venue("Grand Arena", "Mumbai", "123 Main St", 500);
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
    void bookTickets_availableSeats_success() {
        BookingRequest request = new BookingRequest(2L, 1L, Arrays.asList(1L, 2L), null);

        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(seatRepository.findByIdInAndEventId(Arrays.asList(1L, 2L), 1L))
                .thenReturn(Arrays.asList(seat1, seat2));
        when(seatHoldService.getUserHoldsForEvent(2L, 1L)).thenReturn(Collections.emptyList());
        when(offerService.calculateDiscount(null, 1L, new BigDecimal("10000")))
                .thenReturn(BigDecimal.ZERO);
        when(seatRepository.save(any(Seat.class))).thenAnswer(inv -> inv.getArgument(0));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> {
            Booking b = inv.getArgument(0);
            b.setId(1L);
            return b;
        });

        BookingResponse response = bookingService.bookTickets(request);

        assertEquals(1L, response.getBookingId());
        assertEquals("Rock Concert", response.getEventName());
        assertEquals(new BigDecimal("10000"), response.getTotalAmount());
        assertEquals(BookingStatus.CONFIRMED, response.getStatus());
        assertEquals(2, response.getSeatLabels().size());
    }

    @Test
    void bookTickets_withOffer_appliesDiscount() {
        BookingRequest request = new BookingRequest(2L, 1L, Arrays.asList(1L), "EARLY20");

        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(seatRepository.findByIdInAndEventId(Arrays.asList(1L), 1L))
                .thenReturn(Arrays.asList(seat1));
        when(seatHoldService.getUserHoldsForEvent(2L, 1L)).thenReturn(Collections.emptyList());
        when(offerService.calculateDiscount("EARLY20", 1L, new BigDecimal("5000")))
                .thenReturn(new BigDecimal("1000"));
        when(seatRepository.save(any(Seat.class))).thenAnswer(inv -> inv.getArgument(0));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> {
            Booking b = inv.getArgument(0);
            b.setId(1L);
            return b;
        });

        BookingResponse response = bookingService.bookTickets(request);

        assertEquals(new BigDecimal("5000"), response.getTotalAmount());
        assertEquals(new BigDecimal("1000"), response.getDiscountAmount());
        assertEquals(new BigDecimal("4000"), response.getFinalAmount());
        assertEquals("EARLY20", response.getOfferCode());
    }

    @Test
    void bookTickets_userNotFound() {
        BookingRequest request = new BookingRequest(99L, 1L, Arrays.asList(1L), null);
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> bookingService.bookTickets(request));
    }

    @Test
    void bookTickets_eventNotFound() {
        BookingRequest request = new BookingRequest(2L, 99L, Arrays.asList(1L), null);
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(eventRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EventNotFoundException.class, () -> bookingService.bookTickets(request));
    }

    @Test
    void bookTickets_seatsNotFound() {
        BookingRequest request = new BookingRequest(2L, 1L, Arrays.asList(1L, 99L), null);
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(seatRepository.findByIdInAndEventId(Arrays.asList(1L, 99L), 1L))
                .thenReturn(Arrays.asList(seat1));

        assertThrows(IllegalArgumentException.class, () -> bookingService.bookTickets(request));
    }

    @Test
    void bookTickets_seatAlreadyBooked() {
        seat1.setStatus(SeatStatus.BOOKED);
        BookingRequest request = new BookingRequest(2L, 1L, Arrays.asList(1L), null);
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(seatRepository.findByIdInAndEventId(Arrays.asList(1L), 1L))
                .thenReturn(Arrays.asList(seat1));
        when(seatHoldService.getUserHoldsForEvent(2L, 1L)).thenReturn(Collections.emptyList());

        assertThrows(SeatAlreadyBookedException.class, () -> bookingService.bookTickets(request));
    }

    @Test
    void bookTickets_seatHeldByAnotherUser() {
        seat1.setStatus(SeatStatus.HELD);
        BookingRequest request = new BookingRequest(2L, 1L, Arrays.asList(1L), null);
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(seatRepository.findByIdInAndEventId(Arrays.asList(1L), 1L))
                .thenReturn(Arrays.asList(seat1));
        when(seatHoldService.getUserHoldsForEvent(2L, 1L)).thenReturn(Collections.emptyList());

        assertThrows(SeatAlreadyBookedException.class, () -> bookingService.bookTickets(request));
    }

    @Test
    void bookTickets_seatHeldByUser_holdExpired() {
        seat1.setStatus(SeatStatus.HELD);
        SeatHold expiredHold = new SeatHold(seat1, user,
                LocalDateTime.now().minusMinutes(15), LocalDateTime.now().minusMinutes(5));
        expiredHold.setId(1L);

        BookingRequest request = new BookingRequest(2L, 1L, Arrays.asList(1L), null);
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(seatRepository.findByIdInAndEventId(Arrays.asList(1L), 1L))
                .thenReturn(Arrays.asList(seat1));
        when(seatHoldService.getUserHoldsForEvent(2L, 1L))
                .thenReturn(List.of(expiredHold));

        assertThrows(SeatHoldExpiredException.class, () -> bookingService.bookTickets(request));
    }

    @Test
    void bookTickets_seatHeldByUser_validHold_success() {
        seat1.setStatus(SeatStatus.HELD);
        SeatHold validHold = new SeatHold(seat1, user,
                LocalDateTime.now().minusMinutes(5), LocalDateTime.now().plusMinutes(5));
        validHold.setId(1L);

        BookingRequest request = new BookingRequest(2L, 1L, Arrays.asList(1L), null);
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(seatRepository.findByIdInAndEventId(Arrays.asList(1L), 1L))
                .thenReturn(Arrays.asList(seat1));
        when(seatHoldService.getUserHoldsForEvent(2L, 1L))
                .thenReturn(List.of(validHold));
        when(offerService.calculateDiscount(null, 1L, new BigDecimal("5000")))
                .thenReturn(BigDecimal.ZERO);
        when(seatRepository.save(any(Seat.class))).thenAnswer(inv -> inv.getArgument(0));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> {
            Booking b = inv.getArgument(0);
            b.setId(1L);
            return b;
        });

        BookingResponse response = bookingService.bookTickets(request);

        assertEquals(BookingStatus.CONFIRMED, response.getStatus());
        assertEquals(SeatStatus.BOOKED, seat1.getStatus());
    }

    @Test
    void getBooking_success() {
        Booking booking = new Booking(user, event, List.of(seat1),
                new BigDecimal("5000"), null, BigDecimal.ZERO);
        booking.setId(1L);
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

        BookingResponse response = bookingService.getBooking(1L);

        assertEquals(1L, response.getBookingId());
        assertEquals("Rock Concert", response.getEventName());
    }

    @Test
    void getBooking_notFound() {
        when(bookingRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> bookingService.getBooking(99L));
    }

    @Test
    void cancelBooking_success() {
        seat1.setStatus(SeatStatus.BOOKED);
        Booking booking = new Booking(user, event, List.of(seat1),
                new BigDecimal("5000"), null, BigDecimal.ZERO);
        booking.setId(1L);
        booking.setStatus(BookingStatus.CONFIRMED);

        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));
        when(seatRepository.save(any(Seat.class))).thenAnswer(inv -> inv.getArgument(0));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));

        BookingResponse response = bookingService.cancelBooking(1L);

        assertEquals(BookingStatus.CANCELLED, response.getStatus());
        assertEquals(SeatStatus.AVAILABLE, seat1.getStatus());
    }

    @Test
    void cancelBooking_alreadyCancelled() {
        Booking booking = new Booking(user, event, List.of(seat1),
                new BigDecimal("5000"), null, BigDecimal.ZERO);
        booking.setId(1L);
        booking.setStatus(BookingStatus.CANCELLED);

        when(bookingRepository.findById(1L)).thenReturn(Optional.of(booking));

        assertThrows(IllegalArgumentException.class, () -> bookingService.cancelBooking(1L));
    }

    @Test
    void cancelBooking_notFound() {
        when(bookingRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> bookingService.cancelBooking(99L));
    }

    @Test
    void getUserBookings_returnsBookings() {
        Booking booking = new Booking(user, event, List.of(seat1),
                new BigDecimal("5000"), null, BigDecimal.ZERO);
        booking.setId(1L);
        when(bookingRepository.findByUserId(2L)).thenReturn(List.of(booking));

        List<BookingResponse> result = bookingService.getUserBookings(2L);

        assertEquals(1, result.size());
    }

    @Test
    void getUserBookings_noBookings() {
        when(bookingRepository.findByUserId(2L)).thenReturn(Collections.emptyList());

        List<BookingResponse> result = bookingService.getUserBookings(2L);

        assertTrue(result.isEmpty());
    }
}
