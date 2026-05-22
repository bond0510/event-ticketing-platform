package com.ticketing.repository;

import com.ticketing.model.Offer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OfferRepository extends JpaRepository<Offer, Long> {

    @Query("SELECT o FROM Offer o WHERE o.event.id = :eventId AND o.active = true AND o.validFrom <= :now AND o.validUntil >= :now")
    List<Offer> findActiveOffersByEventId(@Param("eventId") Long eventId, @Param("now") LocalDateTime now);

    Optional<Offer> findByCodeAndEventId(String code, Long eventId);
}
