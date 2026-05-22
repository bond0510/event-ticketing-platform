package com.ticketing.controller;

import com.ticketing.dto.EventResponse;
import com.ticketing.model.Offer;
import com.ticketing.service.EventService;
import com.ticketing.service.OfferService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;
    private final OfferService offerService;

    public EventController(EventService eventService, OfferService offerService) {
        this.eventService = eventService;
        this.offerService = offerService;
    }

    @GetMapping
    public ResponseEntity<List<EventResponse>> browseEvents(
            @RequestParam String city,
            @RequestParam(required = false) String category) {
        return ResponseEntity.ok(eventService.browseEventsByCity(city, category));
    }

    @GetMapping("/{eventId}")
    public ResponseEntity<EventResponse> getEvent(@PathVariable Long eventId) {
        return ResponseEntity.ok(eventService.getEvent(eventId));
    }

    @GetMapping("/{eventId}/offers")
    public ResponseEntity<List<Offer>> getActiveOffers(@PathVariable Long eventId) {
        return ResponseEntity.ok(offerService.getActiveOffers(eventId));
    }
}
