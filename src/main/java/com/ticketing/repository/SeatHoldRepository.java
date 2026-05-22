package com.ticketing.repository;

import com.ticketing.model.SeatHold;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SeatHoldRepository extends JpaRepository<SeatHold, Long> {

    List<SeatHold> findByActiveTrueAndHoldExpiryTimeBefore(LocalDateTime now);

    List<SeatHold> findByUserIdAndActiveTrueAndSeatEventId(Long userId, Long eventId);

    List<SeatHold> findBySeatIdAndActiveTrue(Long seatId);
}
