package com.ticketing.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ExceptionTest {

    @Test
    void eventNotFoundException() {
        EventNotFoundException ex = new EventNotFoundException(42L);
        assertEquals("Event not found with id: 42", ex.getMessage());
    }

    @Test
    void userNotFoundException() {
        UserNotFoundException ex = new UserNotFoundException(7L);
        assertEquals("User not found with id: 7", ex.getMessage());
    }

    @Test
    void seatAlreadyBookedException() {
        SeatAlreadyBookedException ex = new SeatAlreadyBookedException("Seat A1 booked");
        assertEquals("Seat A1 booked", ex.getMessage());
    }

    @Test
    void seatHoldExpiredException() {
        SeatHoldExpiredException ex = new SeatHoldExpiredException("Hold expired");
        assertEquals("Hold expired", ex.getMessage());
    }

    @Test
    void invalidOfferException() {
        InvalidOfferException ex = new InvalidOfferException("Invalid code");
        assertEquals("Invalid code", ex.getMessage());
    }
}
