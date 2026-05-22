package com.ticketing.controller;

import com.ticketing.dto.SeatHoldRequest;
import com.ticketing.dto.SeatLayoutResponse;
import com.ticketing.model.SeatHold;
import com.ticketing.service.SeatHoldService;
import com.ticketing.service.SeatService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class SeatController {

    private final SeatService seatService;
    private final SeatHoldService seatHoldService;

    public SeatController(SeatService seatService, SeatHoldService seatHoldService) {
        this.seatService = seatService;
        this.seatHoldService = seatHoldService;
    }

    @GetMapping("/events/{eventId}/seats")
    public ResponseEntity<SeatLayoutResponse> getSeatLayout(@PathVariable Long eventId) {
        return ResponseEntity.ok(seatService.getSeatLayout(eventId));
    }

    @PostMapping("/seats/hold")
    public ResponseEntity<List<SeatHold>> holdSeats(@Valid @RequestBody SeatHoldRequest request) {
        return ResponseEntity.ok(seatHoldService.holdSeats(request));
    }
}
