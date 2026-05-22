package com.ticketing.dto;

import com.ticketing.model.enums.SeatCategory;
import com.ticketing.model.enums.SeatStatus;

import java.math.BigDecimal;
import java.util.List;

public class SeatLayoutResponse {

    private Long eventId;
    private String eventName;
    private List<SeatInfo> seats;

    public SeatLayoutResponse() {}

    public Long getEventId() { return eventId; }
    public void setEventId(Long eventId) { this.eventId = eventId; }
    public String getEventName() { return eventName; }
    public void setEventName(String eventName) { this.eventName = eventName; }
    public List<SeatInfo> getSeats() { return seats; }
    public void setSeats(List<SeatInfo> seats) { this.seats = seats; }

    public static class SeatInfo {
        private Long seatId;
        private String label;
        private String row;
        private int number;
        private SeatCategory category;
        private BigDecimal price;
        private SeatStatus status;

        public SeatInfo() {}

        public SeatInfo(Long seatId, String label, String row, int number,
                        SeatCategory category, BigDecimal price, SeatStatus status) {
            this.seatId = seatId;
            this.label = label;
            this.row = row;
            this.number = number;
            this.category = category;
            this.price = price;
            this.status = status;
        }

        public Long getSeatId() { return seatId; }
        public void setSeatId(Long seatId) { this.seatId = seatId; }
        public String getLabel() { return label; }
        public void setLabel(String label) { this.label = label; }
        public String getRow() { return row; }
        public void setRow(String row) { this.row = row; }
        public int getNumber() { return number; }
        public void setNumber(int number) { this.number = number; }
        public SeatCategory getCategory() { return category; }
        public void setCategory(SeatCategory category) { this.category = category; }
        public BigDecimal getPrice() { return price; }
        public void setPrice(BigDecimal price) { this.price = price; }
        public SeatStatus getStatus() { return status; }
        public void setStatus(SeatStatus status) { this.status = status; }
    }
}
