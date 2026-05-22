package com.ticketing.repository;

import com.ticketing.model.Event;
import com.ticketing.model.enums.EventStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    @Query("SELECT e FROM Event e WHERE e.venue.city = :city AND e.status = :status AND e.eventDate >= :now")
    List<Event> findByCityAndStatusAndDateAfter(
            @Param("city") String city,
            @Param("status") EventStatus status,
            @Param("now") LocalDateTime now);

    @Query("SELECT e FROM Event e WHERE e.venue.city = :city AND e.category = :category AND e.status = :status AND e.eventDate >= :now")
    List<Event> findByCityAndCategoryAndStatusAndDateAfter(
            @Param("city") String city,
            @Param("category") String category,
            @Param("status") EventStatus status,
            @Param("now") LocalDateTime now);

    List<Event> findByOrganizerId(Long organizerId);
}
