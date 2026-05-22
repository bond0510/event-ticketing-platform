package com.ticketing.service;

import com.ticketing.exception.InvalidOfferException;
import com.ticketing.model.Offer;
import com.ticketing.repository.OfferRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OfferService {

    private final OfferRepository offerRepository;

    public OfferService(OfferRepository offerRepository) {
        this.offerRepository = offerRepository;
    }

    public List<Offer> getActiveOffers(Long eventId) {
        return offerRepository.findActiveOffersByEventId(eventId, LocalDateTime.now());
    }

    public BigDecimal calculateDiscount(String offerCode, Long eventId, BigDecimal totalAmount) {
        if (offerCode == null || offerCode.isBlank()) {
            return BigDecimal.ZERO;
        }

        Offer offer = offerRepository.findByCodeAndEventId(offerCode, eventId)
                .orElseThrow(() -> new InvalidOfferException("Offer code '" + offerCode + "' not found for this event"));

        if (!offer.isCurrentlyValid()) {
            throw new InvalidOfferException("Offer code '" + offerCode + "' is expired or not yet active");
        }

        return totalAmount.multiply(offer.getDiscountPercent())
                .divide(BigDecimal.valueOf(100));
    }
}
