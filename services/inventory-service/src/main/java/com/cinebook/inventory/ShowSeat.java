package com.cinebook.inventory;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "show_seats")
public class ShowSeat {
    public enum Status { AVAILABLE, HELD, CONFIRMED }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "show_id", nullable = false)
    private Long showId;
    @Column(name = "row_label", nullable = false, length = 3)
    private String rowLabel;
    @Column(name = "seat_number", nullable = false)
    private int seatNumber;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Status status;
    @Column(name = "reservation_id")
    private UUID reservationId;
    @Column(name = "hold_expires_at")
    private Instant holdExpiresAt;

    protected ShowSeat() { }

    public ShowSeat(Long showId, String rowLabel, int seatNumber, BigDecimal price) {
        this.showId = showId;
        this.rowLabel = rowLabel;
        this.seatNumber = seatNumber;
        this.price = price;
        this.status = Status.AVAILABLE;
    }

    public Long getId() { return id; }
    public Long getShowId() { return showId; }
    public String getRowLabel() { return rowLabel; }
    public int getSeatNumber() { return seatNumber; }
    public BigDecimal getPrice() { return price; }
    public Status getStatus() { return status; }
    public UUID getReservationId() { return reservationId; }
    public Instant getHoldExpiresAt() { return holdExpiresAt; }

    public boolean isClaimable(Instant now) {
        return status == Status.AVAILABLE ||
                (status == Status.HELD && holdExpiresAt != null && !holdExpiresAt.isAfter(now));
    }

    public void hold(UUID id, Instant expiry) {
        status = Status.HELD;
        reservationId = id;
        holdExpiresAt = expiry;
    }
}
