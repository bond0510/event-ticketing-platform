package com.ticketing.dto;

import com.ticketing.model.enums.BookingStatus;
import com.ticketing.model.enums.EventStatus;
import com.ticketing.model.enums.SeatCategory;
import com.ticketing.model.enums.SeatStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DtoTest {

    @Test
    void bookingRequest_gettersSetters() {
        BookingRequest req = new BookingRequest();
        req.setUserId(1L);
        req.setEventId(2L);
        req.setSeatIds(Arrays.asList(3L, 4L));
        req.setOfferCode("CODE");

        assertEquals(1L, req.getUserId());
        assertEquals(2L, req.getEventId());
        assertEquals(2, req.getSeatIds().size());
        assertEquals("CODE", req.getOfferCode());
    }

    @Test
    void bookingRequest_constructor() {
        BookingRequest req = new BookingRequest(1L, 2L, Arrays.asList(3L), "CODE");
        assertEquals(1L, req.getUserId());
        assertEquals("CODE", req.getOfferCode());
    }

    @Test
    void seatHoldRequest_gettersSetters() {
        SeatHoldRequest req = new SeatHoldRequest();
        req.setUserId(1L);
        req.setEventId(2L);
        req.setSeatIds(Arrays.asList(3L));

        assertEquals(1L, req.getUserId());
        assertEquals(2L, req.getEventId());
        assertEquals(1, req.getSeatIds().size());
    }

    @Test
    void seatHoldRequest_constructor() {
        SeatHoldRequest req = new SeatHoldRequest(1L, 2L, Arrays.asList(3L, 4L));
        assertEquals(2, req.getSeatIds().size());
    }

    @Test
    void bookingResponse_gettersSetters() {
        BookingResponse resp = new BookingResponse();
        resp.setBookingId(1L);
        resp.setEventName("Concert");
        resp.setVenueName("Arena");
        resp.setEventDate(LocalDateTime.of(2026, 7, 15, 19, 0));
        resp.setSeatLabels(List.of("A1"));
        resp.setTotalAmount(new BigDecimal("5000"));
        resp.setDiscountAmount(new BigDecimal("500"));
        resp.setFinalAmount(new BigDecimal("4500"));
        resp.setOfferCode("CODE");
        resp.setStatus(BookingStatus.CONFIRMED);
        resp.setBookingTime(LocalDateTime.now());

        assertEquals(1L, resp.getBookingId());
        assertEquals("Concert", resp.getEventName());
        assertEquals("Arena", resp.getVenueName());
        assertEquals(new BigDecimal("5000"), resp.getTotalAmount());
        assertEquals(new BigDecimal("4500"), resp.getFinalAmount());
    }

    @Test
    void eventResponse_gettersSetters() {
        EventResponse resp = new EventResponse();
        resp.setId(1L);
        resp.setName("Concert");
        resp.setDescription("desc");
        resp.setCategory("Music");
        resp.setEventDate(LocalDateTime.of(2026, 7, 15, 19, 0));
        resp.setVenueName("Arena");
        resp.setCity("Mumbai");
        resp.setTotalSeats(100);
        resp.setAvailableSeats(50);
        resp.setStatus(EventStatus.PUBLISHED);

        assertEquals(1L, resp.getId());
        assertEquals("Concert", resp.getName());
        assertEquals(100, resp.getTotalSeats());
        assertEquals(50, resp.getAvailableSeats());
    }

    @Test
    void seatLayoutResponse_gettersSetters() {
        SeatLayoutResponse resp = new SeatLayoutResponse();
        resp.setEventId(1L);
        resp.setEventName("Concert");

        SeatLayoutResponse.SeatInfo info = new SeatLayoutResponse.SeatInfo();
        info.setSeatId(1L);
        info.setLabel("A1");
        info.setRow("A");
        info.setNumber(1);
        info.setCategory(SeatCategory.VIP);
        info.setPrice(new BigDecimal("5000"));
        info.setStatus(SeatStatus.AVAILABLE);

        resp.setSeats(List.of(info));

        assertEquals(1L, resp.getEventId());
        assertEquals(1, resp.getSeats().size());
        assertEquals("A1", resp.getSeats().get(0).getLabel());
    }

    @Test
    void seatInfo_constructor() {
        SeatLayoutResponse.SeatInfo info = new SeatLayoutResponse.SeatInfo(
                1L, "A1", "A", 1, SeatCategory.VIP, new BigDecimal("5000"), SeatStatus.AVAILABLE);
        assertEquals(1L, info.getSeatId());
        assertEquals("A1", info.getLabel());
    }
}
