package com.ticketing.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class BookingRequest {

    @NotNull
    private Long userId;

    @NotNull
    private Long eventId;

    @NotEmpty
    private List<Long> seatIds;

    private String offerCode;

    public BookingRequest() {}

    public BookingRequest(Long userId, Long eventId, List<Long> seatIds, String offerCode) {
        this.userId = userId;
        this.eventId = eventId;
        this.seatIds = seatIds;
        this.offerCode = offerCode;
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getEventId() { return eventId; }
    public void setEventId(Long eventId) { this.eventId = eventId; }
    public List<Long> getSeatIds() { return seatIds; }
    public void setSeatIds(List<Long> seatIds) { this.seatIds = seatIds; }
    public String getOfferCode() { return offerCode; }
    public void setOfferCode(String offerCode) { this.offerCode = offerCode; }
}
