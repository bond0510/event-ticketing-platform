package com.ticketing.service;

import com.ticketing.dto.EventResponse;
import com.ticketing.exception.EventNotFoundException;
import com.ticketing.model.Event;
import com.ticketing.model.Seat;
import com.ticketing.model.enums.EventStatus;
import com.ticketing.model.enums.SeatStatus;
import com.ticketing.repository.EventRepository;
import com.ticketing.repository.SeatRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final SeatRepository seatRepository;

    public EventService(EventRepository eventRepository, SeatRepository seatRepository) {
        this.eventRepository = eventRepository;
        this.seatRepository = seatRepository;
    }

    public List<EventResponse> browseEventsByCity(String city, String category) {
        List<Event> events;
        if (category != null && !category.isBlank()) {
            events = eventRepository.findByCityAndCategoryAndStatusAndDateAfter(
                    city, category, EventStatus.PUBLISHED, LocalDateTime.now());
        } else {
            events = eventRepository.findByCityAndStatusAndDateAfter(
                    city, EventStatus.PUBLISHED, LocalDateTime.now());
        }
        return events.stream().map(this::toEventResponse).collect(Collectors.toList());
    }

    public EventResponse getEvent(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new EventNotFoundException(eventId));
        return toEventResponse(event);
    }

    public Event getEventEntity(Long eventId) {
        return eventRepository.findById(eventId)
                .orElseThrow(() -> new EventNotFoundException(eventId));
    }

    private EventResponse toEventResponse(Event event) {
        EventResponse response = new EventResponse();
        response.setId(event.getId());
        response.setName(event.getName());
        response.setDescription(event.getDescription());
        response.setCategory(event.getCategory());
        response.setEventDate(event.getEventDate());
        response.setStatus(event.getStatus());

        if (event.getVenue() != null) {
            response.setVenueName(event.getVenue().getName());
            response.setCity(event.getVenue().getCity());
        }

        List<Seat> allSeats = seatRepository.findByEventId(event.getId());
        response.setTotalSeats(allSeats.size());
        response.setAvailableSeats((int) allSeats.stream()
                .filter(s -> s.getStatus() == SeatStatus.AVAILABLE)
                .count());

        return response;
    }
}
