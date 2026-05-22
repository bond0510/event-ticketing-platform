package com.ticketing.service;

import com.ticketing.exception.InvalidOfferException;
import com.ticketing.model.Event;
import com.ticketing.model.Offer;
import com.ticketing.model.Venue;
import com.ticketing.repository.OfferRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OfferServiceTest {

    @Mock
    private OfferRepository offerRepository;

    @InjectMocks
    private OfferService offerService;

    private Event event;
    private Offer validOffer;

    @BeforeEach
    void setUp() {
        Venue venue = new Venue("Grand Arena", "Mumbai", "123 Main St", 500);
        venue.setId(1L);
        event = new Event();
        event.setId(1L);

        validOffer = new Offer("EARLY20", "20% off", new BigDecimal("20"),
                LocalDateTime.now().minusDays(10), LocalDateTime.now().plusDays(10), event);
        validOffer.setId(1L);
    }

    @Test
    void getActiveOffers_returnsOffers() {
        when(offerRepository.findActiveOffersByEventId(eq(1L), any(LocalDateTime.class)))
                .thenReturn(Arrays.asList(validOffer));

        List<Offer> result = offerService.getActiveOffers(1L);

        assertEquals(1, result.size());
        assertEquals("EARLY20", result.get(0).getCode());
    }

    @Test
    void calculateDiscount_validOffer() {
        when(offerRepository.findByCodeAndEventId("EARLY20", 1L))
                .thenReturn(Optional.of(validOffer));

        BigDecimal discount = offerService.calculateDiscount("EARLY20", 1L, new BigDecimal("10000"));

        assertTrue(discount.compareTo(new BigDecimal("2000")) == 0);
    }

    @Test
    void calculateDiscount_nullOfferCode_returnsZero() {
        BigDecimal discount = offerService.calculateDiscount(null, 1L, new BigDecimal("10000"));
        assertEquals(BigDecimal.ZERO, discount);
    }

    @Test
    void calculateDiscount_blankOfferCode_returnsZero() {
        BigDecimal discount = offerService.calculateDiscount("  ", 1L, new BigDecimal("10000"));
        assertEquals(BigDecimal.ZERO, discount);
    }

    @Test
    void calculateDiscount_offerNotFound_throwsException() {
        when(offerRepository.findByCodeAndEventId("INVALID", 1L))
                .thenReturn(Optional.empty());

        assertThrows(InvalidOfferException.class,
                () -> offerService.calculateDiscount("INVALID", 1L, new BigDecimal("10000")));
    }

    @Test
    void calculateDiscount_expiredOffer_throwsException() {
        Offer expiredOffer = new Offer("EXPIRED", "Expired offer", new BigDecimal("10"),
                LocalDateTime.now().minusDays(30), LocalDateTime.now().minusDays(1), event);
        expiredOffer.setActive(true);

        when(offerRepository.findByCodeAndEventId("EXPIRED", 1L))
                .thenReturn(Optional.of(expiredOffer));

        assertThrows(InvalidOfferException.class,
                () -> offerService.calculateDiscount("EXPIRED", 1L, new BigDecimal("10000")));
    }

    @Test
    void calculateDiscount_futureOffer_throwsException() {
        Offer futureOffer = new Offer("FUTURE", "Future offer", new BigDecimal("15"),
                LocalDateTime.now().plusDays(10), LocalDateTime.now().plusDays(30), event);
        futureOffer.setActive(true);

        when(offerRepository.findByCodeAndEventId("FUTURE", 1L))
                .thenReturn(Optional.of(futureOffer));

        assertThrows(InvalidOfferException.class,
                () -> offerService.calculateDiscount("FUTURE", 1L, new BigDecimal("10000")));
    }

    @Test
    void calculateDiscount_inactiveOffer_throwsException() {
        Offer inactiveOffer = new Offer("INACTIVE", "Inactive offer", new BigDecimal("10"),
                LocalDateTime.now().minusDays(5), LocalDateTime.now().plusDays(5), event);
        inactiveOffer.setActive(false);

        when(offerRepository.findByCodeAndEventId("INACTIVE", 1L))
                .thenReturn(Optional.of(inactiveOffer));

        assertThrows(InvalidOfferException.class,
                () -> offerService.calculateDiscount("INACTIVE", 1L, new BigDecimal("10000")));
    }
}
