package com.ticketing.service;

import com.ticketing.dto.SeatLayoutResponse;
import com.ticketing.exception.EventNotFoundException;
import com.ticketing.model.Event;
import com.ticketing.model.Seat;
import com.ticketing.repository.EventRepository;
import com.ticketing.repository.SeatRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SeatService {

    private final SeatRepository seatRepository;
    private final EventRepository eventRepository;

    public SeatService(SeatRepository seatRepository, EventRepository eventRepository) {
        this.seatRepository = seatRepository;
        this.eventRepository = eventRepository;
    }

    public SeatLayoutResponse getSeatLayout(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new EventNotFoundException(eventId));

        List<Seat> seats = seatRepository.findByEventId(eventId);

        SeatLayoutResponse response = new SeatLayoutResponse();
        response.setEventId(event.getId());
        response.setEventName(event.getName());
        response.setSeats(seats.stream().map(this::toSeatInfo).collect(Collectors.toList()));
        return response;
    }

    private SeatLayoutResponse.SeatInfo toSeatInfo(Seat seat) {
        return new SeatLayoutResponse.SeatInfo(
                seat.getId(),
                seat.getLabel(),
                seat.getSeatRow(),
                seat.getSeatNumber(),
                seat.getCategory(),
                seat.getPrice(),
                seat.getStatus()
        );
    }
}
