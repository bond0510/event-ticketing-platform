package com.ticketing.model;

import com.ticketing.model.enums.SeatCategory;
import com.ticketing.model.enums.SeatStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;

@Entity
@Table(name = "seats")
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String seatRow;

    private int seatNumber;

    @Enumerated(EnumType.STRING)
    private SeatCategory category;

    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    private SeatStatus status = SeatStatus.AVAILABLE;

    @ManyToOne
    @JoinColumn(name = "event_id")
    private Event event;

    @Version
    private Long version;

    public Seat() {}

    public Seat(String seatRow, int seatNumber, SeatCategory category,
                BigDecimal price, Event event) {
        this.seatRow = seatRow;
        this.seatNumber = seatNumber;
        this.category = category;
        this.price = price;
        this.event = event;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSeatRow() { return seatRow; }
    public void setSeatRow(String seatRow) { this.seatRow = seatRow; }
    public int getSeatNumber() { return seatNumber; }
    public void setSeatNumber(int seatNumber) { this.seatNumber = seatNumber; }
    public SeatCategory getCategory() { return category; }
    public void setCategory(SeatCategory category) { this.category = category; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public SeatStatus getStatus() { return status; }
    public void setStatus(SeatStatus status) { this.status = status; }
    public Event getEvent() { return event; }
    public void setEvent(Event event) { this.event = event; }
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }

    public String getLabel() {
        return seatRow + seatNumber;
    }
}
