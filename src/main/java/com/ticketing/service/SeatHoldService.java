package com.ticketing.service;

import com.ticketing.dto.SeatHoldRequest;
import com.ticketing.exception.SeatAlreadyBookedException;
import com.ticketing.exception.UserNotFoundException;
import com.ticketing.model.Seat;
import com.ticketing.model.SeatHold;
import com.ticketing.model.User;
import com.ticketing.model.enums.SeatStatus;
import com.ticketing.repository.SeatHoldRepository;
import com.ticketing.repository.SeatRepository;
import com.ticketing.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class SeatHoldService {

    private static final Logger log = LoggerFactory.getLogger(SeatHoldService.class);
    private static final int HOLD_DURATION_MINUTES = 10;

    private final SeatHoldRepository seatHoldRepository;
    private final SeatRepository seatRepository;
    private final UserRepository userRepository;

    public SeatHoldService(SeatHoldRepository seatHoldRepository,
                           SeatRepository seatRepository,
                           UserRepository userRepository) {
        this.seatHoldRepository = seatHoldRepository;
        this.seatRepository = seatRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public List<SeatHold> holdSeats(SeatHoldRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new UserNotFoundException(request.getUserId()));

        List<Seat> seats = seatRepository.findByIdInAndEventId(request.getSeatIds(), request.getEventId());

        if (seats.size() != request.getSeatIds().size()) {
            throw new IllegalArgumentException("Some seats were not found for this event");
        }

        for (Seat seat : seats) {
            if (seat.getStatus() != SeatStatus.AVAILABLE) {
                throw new SeatAlreadyBookedException(
                        "Seat " + seat.getLabel() + " is not available (status: " + seat.getStatus() + ")");
            }
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiry = now.plusMinutes(HOLD_DURATION_MINUTES);

        List<SeatHold> holds = new ArrayList<>();
        for (Seat seat : seats) {
            seat.setStatus(SeatStatus.HELD);
            seatRepository.save(seat);

            SeatHold hold = new SeatHold(seat, user, now, expiry);
            holds.add(seatHoldRepository.save(hold));
        }

        return holds;
    }

    @Transactional
    @Scheduled(fixedRate = 60000)
    public void releaseExpiredHolds() {
        List<SeatHold> expiredHolds = seatHoldRepository
                .findByActiveTrueAndHoldExpiryTimeBefore(LocalDateTime.now());

        for (SeatHold hold : expiredHolds) {
            hold.setActive(false);
            seatHoldRepository.save(hold);

            Seat seat = hold.getSeat();
            if (seat.getStatus() == SeatStatus.HELD) {
                seat.setStatus(SeatStatus.AVAILABLE);
                seatRepository.save(seat);
            }
            log.info("Released expired hold for seat {} (hold id: {})", seat.getLabel(), hold.getId());
        }
    }

    @Transactional
    public void deactivateHoldsForSeats(List<Long> seatIds) {
        for (Long seatId : seatIds) {
            List<SeatHold> holds = seatHoldRepository.findBySeatIdAndActiveTrue(seatId);
            for (SeatHold hold : holds) {
                hold.setActive(false);
                seatHoldRepository.save(hold);
            }
        }
    }

    public List<SeatHold> getUserHoldsForEvent(Long userId, Long eventId) {
        return seatHoldRepository.findByUserIdAndActiveTrueAndSeatEventId(userId, eventId);
    }
}
