package com.ticketing.exception;

public class SeatHoldExpiredException extends RuntimeException {

    public SeatHoldExpiredException(String message) {
        super(message);
    }
}
