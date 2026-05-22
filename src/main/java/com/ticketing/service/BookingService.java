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
import com.ticketing.model.enums.BookingStatus;
import com.ticketing.model.enums.SeatStatus;
import com.ticketing.repository.BookingRepository;
import com.ticketing.repository.EventRepository;
import com.ticketing.repository.SeatRepository;
import com.ticketing.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final SeatRepository seatRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final OfferService offerService;
    private final SeatHoldService seatHoldService;

    public BookingService(BookingRepository bookingRepository,
                          SeatRepository seatRepository,
                          EventRepository eventRepository,
                          UserRepository userRepository,
                          OfferService offerService,
                          SeatHoldService seatHoldService) {
        this.bookingRepository = bookingRepository;
        this.seatRepository = seatRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
        this.offerService = offerService;
        this.seatHoldService = seatHoldService;
    }

    @Transactional
    public BookingResponse bookTickets(BookingRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new UserNotFoundException(request.getUserId()));

        Event event = eventRepository.findById(request.getEventId())
                .orElseThrow(() -> new EventNotFoundException(request.getEventId()));

        List<Seat> seats = seatRepository.findByIdInAndEventId(request.getSeatIds(), request.getEventId());

        if (seats.size() != request.getSeatIds().size()) {
            throw new IllegalArgumentException("Some seats were not found for this event");
        }

        // Verify seats are either AVAILABLE or HELD by this user
        List<SeatHold> userHolds = seatHoldService.getUserHoldsForEvent(
                request.getUserId(), request.getEventId());
        List<Long> allUserHeldSeatIds = userHolds.stream()
                .map(h -> h.getSeat().getId())
                .collect(Collectors.toList());

        for (Seat seat : seats) {
            if (seat.getStatus() == SeatStatus.BOOKED) {
                throw new SeatAlreadyBookedException("Seat " + seat.getLabel() + " is already booked");
            }
            if (seat.getStatus() == SeatStatus.HELD) {
                if (!allUserHeldSeatIds.contains(seat.getId())) {
                    throw new SeatAlreadyBookedException("Seat " + seat.getLabel() + " is held by another user");
                }
                boolean holdStillValid = userHolds.stream()
                        .filter(h -> h.getSeat().getId().equals(seat.getId()))
                        .anyMatch(h -> !h.isExpired());
                if (!holdStillValid) {
                    throw new SeatHoldExpiredException("Hold for seat " + seat.getLabel() + " has expired");
                }
            }
        }

        // Calculate total
        BigDecimal totalAmount = seats.stream()
                .map(Seat::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Apply discount
        BigDecimal discountAmount = offerService.calculateDiscount(
                request.getOfferCode(), request.getEventId(), totalAmount);

        // Mark seats as booked
        for (Seat seat : seats) {
            seat.setStatus(SeatStatus.BOOKED);
            seatRepository.save(seat);
        }

        // Deactivate any holds on these seats
        seatHoldService.deactivateHoldsForSeats(
                seats.stream().map(Seat::getId).collect(Collectors.toList()));

        Booking booking = new Booking(user, event, seats, totalAmount,
                request.getOfferCode(), discountAmount);
        booking = bookingRepository.save(booking);

        return toBookingResponse(booking);
    }

    public BookingResponse getBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found with id: " + bookingId));
        return toBookingResponse(booking);
    }

    @Transactional
    public BookingResponse cancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found with id: " + bookingId));

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new IllegalArgumentException("Booking is already cancelled");
        }

        booking.setStatus(BookingStatus.CANCELLED);

        for (Seat seat : booking.getSeats()) {
            seat.setStatus(SeatStatus.AVAILABLE);
            seatRepository.save(seat);
        }

        bookingRepository.save(booking);
        return toBookingResponse(booking);
    }

    public List<BookingResponse> getUserBookings(Long userId) {
        return bookingRepository.findByUserId(userId).stream()
                .map(this::toBookingResponse)
                .collect(Collectors.toList());
    }

    private BookingResponse toBookingResponse(Booking booking) {
        BookingResponse response = new BookingResponse();
        response.setBookingId(booking.getId());
        response.setEventName(booking.getEvent().getName());
        response.setVenueName(booking.getEvent().getVenue().getName());
        response.setEventDate(booking.getEvent().getEventDate());
        response.setSeatLabels(booking.getSeats().stream()
                .map(Seat::getLabel)
                .collect(Collectors.toList()));
        response.setTotalAmount(booking.getTotalAmount());
        response.setDiscountAmount(booking.getDiscountAmount());
        response.setFinalAmount(booking.getTotalAmount().subtract(booking.getDiscountAmount()));
        response.setOfferCode(booking.getOfferCode());
        response.setStatus(booking.getStatus());
        response.setBookingTime(booking.getBookingTime());
        return response;
    }
}
