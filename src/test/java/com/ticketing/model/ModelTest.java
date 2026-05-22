package com.ticketing.model;

import com.ticketing.model.enums.BookingStatus;
import com.ticketing.model.enums.EventStatus;
import com.ticketing.model.enums.SeatCategory;
import com.ticketing.model.enums.SeatStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ModelTest {

    @Test
    void venue_gettersSetters() {
        Venue venue = new Venue();
        venue.setId(1L);
        venue.setName("Arena");
        venue.setCity("Mumbai");
        venue.setAddress("Main St");
        venue.setTotalCapacity(1000);

        assertEquals(1L, venue.getId());
        assertEquals("Arena", venue.getName());
        assertEquals("Mumbai", venue.getCity());
        assertEquals("Main St", venue.getAddress());
        assertEquals(1000, venue.getTotalCapacity());
    }

    @Test
    void venue_constructor() {
        Venue venue = new Venue("Arena", "Mumbai", "Main St", 1000);
        assertEquals("Arena", venue.getName());
        assertEquals("Mumbai", venue.getCity());
    }

    @Test
    void user_gettersSetters() {
        User user = new User();
        user.setId(1L);
        user.setName("Alice");
        user.setEmail("alice@test.com");
        user.setPhone("123");
        user.setOrganizer(true);

        assertEquals(1L, user.getId());
        assertEquals("Alice", user.getName());
        assertEquals("alice@test.com", user.getEmail());
        assertEquals("123", user.getPhone());
        assertTrue(user.isOrganizer());
    }

    @Test
    void user_constructor() {
        User user = new User("Alice", "alice@test.com", "123", true);
        assertEquals("Alice", user.getName());
        assertTrue(user.isOrganizer());
    }

    @Test
    void user_passwordAndRole() {
        User user = new User();
        user.setPassword("secret");
        assertEquals("secret", user.getPassword());

        user.setOrganizer(true);
        assertEquals("ROLE_ORGANIZER", user.getRole());

        user.setOrganizer(false);
        assertEquals("ROLE_CUSTOMER", user.getRole());
    }

    @Test
    void event_gettersSetters() {
        Event event = new Event();
        Venue venue = new Venue("Arena", "Mumbai", "Main St", 500);
        User organizer = new User("Alice", "a@b.com", "123", true);

        event.setId(1L);
        event.setName("Concert");
        event.setDescription("A concert");
        event.setCategory("Music");
        event.setEventDate(LocalDateTime.of(2026, 7, 15, 19, 0));
        event.setVenue(venue);
        event.setOrganizer(organizer);
        event.setStatus(EventStatus.PUBLISHED);

        assertEquals(1L, event.getId());
        assertEquals("Concert", event.getName());
        assertEquals("A concert", event.getDescription());
        assertEquals("Music", event.getCategory());
        assertEquals(venue, event.getVenue());
        assertEquals(organizer, event.getOrganizer());
        assertEquals(EventStatus.PUBLISHED, event.getStatus());
    }

    @Test
    void event_constructor() {
        Venue venue = new Venue("Arena", "Mumbai", "Main St", 500);
        User org = new User("Alice", "a@b.com", "123", true);
        Event event = new Event("Concert", "desc", "Music",
                LocalDateTime.of(2026, 7, 15, 19, 0), venue, org);
        assertEquals("Concert", event.getName());
    }

    @Test
    void seat_gettersSetters() {
        Seat seat = new Seat();
        Event event = new Event();
        seat.setId(1L);
        seat.setSeatRow("A");
        seat.setSeatNumber(1);
        seat.setCategory(SeatCategory.VIP);
        seat.setPrice(new BigDecimal("5000"));
        seat.setStatus(SeatStatus.AVAILABLE);
        seat.setEvent(event);
        seat.setVersion(0L);

        assertEquals(1L, seat.getId());
        assertEquals("A", seat.getSeatRow());
        assertEquals(1, seat.getSeatNumber());
        assertEquals(SeatCategory.VIP, seat.getCategory());
        assertEquals(new BigDecimal("5000"), seat.getPrice());
        assertEquals(SeatStatus.AVAILABLE, seat.getStatus());
        assertEquals(event, seat.getEvent());
        assertEquals(0L, seat.getVersion());
        assertEquals("A1", seat.getLabel());
    }

    @Test
    void seat_constructor() {
        Event event = new Event();
        Seat seat = new Seat("B", 3, SeatCategory.PREMIUM, new BigDecimal("3000"), event);
        assertEquals("B3", seat.getLabel());
    }

    @Test
    void seatHold_gettersSetters() {
        SeatHold hold = new SeatHold();
        Seat seat = new Seat();
        User user = new User();
        LocalDateTime start = LocalDateTime.now();
        LocalDateTime expiry = start.plusMinutes(10);

        hold.setId(1L);
        hold.setSeat(seat);
        hold.setUser(user);
        hold.setHoldStartTime(start);
        hold.setHoldExpiryTime(expiry);
        hold.setActive(true);

        assertEquals(1L, hold.getId());
        assertEquals(seat, hold.getSeat());
        assertEquals(user, hold.getUser());
        assertEquals(start, hold.getHoldStartTime());
        assertEquals(expiry, hold.getHoldExpiryTime());
        assertTrue(hold.isActive());
        assertFalse(hold.isExpired());
    }

    @Test
    void seatHold_isExpired() {
        SeatHold hold = new SeatHold();
        hold.setHoldExpiryTime(LocalDateTime.now().minusMinutes(1));
        assertTrue(hold.isExpired());
    }

    @Test
    void seatHold_constructor() {
        Seat seat = new Seat();
        User user = new User();
        LocalDateTime start = LocalDateTime.now();
        LocalDateTime expiry = start.plusMinutes(10);
        SeatHold hold = new SeatHold(seat, user, start, expiry);
        assertEquals(seat, hold.getSeat());
        assertFalse(hold.isExpired());
    }

    @Test
    void offer_gettersSetters() {
        Offer offer = new Offer();
        Event event = new Event();
        LocalDateTime from = LocalDateTime.now().minusDays(1);
        LocalDateTime until = LocalDateTime.now().plusDays(1);

        offer.setId(1L);
        offer.setCode("TEST10");
        offer.setDescription("10% off");
        offer.setDiscountPercent(new BigDecimal("10"));
        offer.setValidFrom(from);
        offer.setValidUntil(until);
        offer.setActive(true);
        offer.setEvent(event);

        assertEquals(1L, offer.getId());
        assertEquals("TEST10", offer.getCode());
        assertEquals("10% off", offer.getDescription());
        assertEquals(new BigDecimal("10"), offer.getDiscountPercent());
        assertEquals(from, offer.getValidFrom());
        assertEquals(until, offer.getValidUntil());
        assertTrue(offer.isActive());
        assertEquals(event, offer.getEvent());
        assertTrue(offer.isCurrentlyValid());
    }

    @Test
    void offer_isCurrentlyValid_expired() {
        Offer offer = new Offer();
        offer.setValidFrom(LocalDateTime.now().minusDays(10));
        offer.setValidUntil(LocalDateTime.now().minusDays(1));
        offer.setActive(true);
        assertFalse(offer.isCurrentlyValid());
    }

    @Test
    void offer_isCurrentlyValid_inactive() {
        Offer offer = new Offer();
        offer.setValidFrom(LocalDateTime.now().minusDays(1));
        offer.setValidUntil(LocalDateTime.now().plusDays(1));
        offer.setActive(false);
        assertFalse(offer.isCurrentlyValid());
    }

    @Test
    void offer_constructor() {
        Event event = new Event();
        Offer offer = new Offer("CODE", "desc", new BigDecimal("15"),
                LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(1), event);
        assertEquals("CODE", offer.getCode());
        assertTrue(offer.isCurrentlyValid());
    }

    @Test
    void booking_gettersSetters() {
        Booking booking = new Booking();
        User user = new User();
        Event event = new Event();
        Venue venue = new Venue("Arena", "Mumbai", "St", 100);
        event.setVenue(venue);
        Seat seat = new Seat("A", 1, SeatCategory.VIP, new BigDecimal("5000"), event);

        booking.setId(1L);
        booking.setUser(user);
        booking.setEvent(event);
        booking.setSeats(List.of(seat));
        booking.setTotalAmount(new BigDecimal("5000"));
        booking.setDiscountAmount(BigDecimal.ZERO);
        booking.setOfferCode("CODE");
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setBookingTime(LocalDateTime.now());

        assertEquals(1L, booking.getId());
        assertEquals(user, booking.getUser());
        assertEquals(event, booking.getEvent());
        assertEquals(1, booking.getSeats().size());
        assertEquals(new BigDecimal("5000"), booking.getTotalAmount());
        assertEquals(BigDecimal.ZERO, booking.getDiscountAmount());
        assertEquals("CODE", booking.getOfferCode());
        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
        assertNotNull(booking.getBookingTime());
    }

    @Test
    void booking_constructor() {
        User user = new User("Bob", "bob@test.com", "123", false);
        Event event = new Event();
        Venue venue = new Venue("Arena", "Mumbai", "St", 100);
        event.setVenue(venue);
        Seat seat = new Seat("A", 1, SeatCategory.VIP, new BigDecimal("5000"), event);

        Booking booking = new Booking(user, event, List.of(seat),
                new BigDecimal("5000"), "CODE", new BigDecimal("500"));
        assertEquals(user, booking.getUser());
        assertEquals(new BigDecimal("500"), booking.getDiscountAmount());
        assertNotNull(booking.getBookingTime());
    }

    @Test
    void enums_allValues() {
        assertEquals(4, EventStatus.values().length);
        assertEquals(3, SeatStatus.values().length);
        assertEquals(4, SeatCategory.values().length);
        assertEquals(3, BookingStatus.values().length);

        assertEquals(EventStatus.DRAFT, EventStatus.valueOf("DRAFT"));
        assertEquals(SeatStatus.HELD, SeatStatus.valueOf("HELD"));
        assertEquals(SeatCategory.ECONOMY, SeatCategory.valueOf("ECONOMY"));
        assertEquals(BookingStatus.PENDING, BookingStatus.valueOf("PENDING"));
    }
}
