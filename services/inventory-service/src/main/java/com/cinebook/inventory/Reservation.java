package com.cinebook.inventory;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "reservations")
public class Reservation {
    public enum Status { HELD, CONFIRMED, EXPIRED, CANCELLED }

    @Id private UUID id;
    @Column(name = "booking_reference", nullable = false, unique = true)
    private UUID bookingReference;
    @Column(name = "show_id", nullable = false)
    private Long showId;
    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;
    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Status status;

    protected Reservation() { }

    public Reservation(UUID id, UUID bookingReference, Long showId, Instant expiresAt, BigDecimal totalAmount) {
        this.id = id;
        this.bookingReference = bookingReference;
        this.showId = showId;
        this.expiresAt = expiresAt;
        this.totalAmount = totalAmount;
        this.status = Status.HELD;
    }

    public UUID getId() { return id; }
    public UUID getBookingReference() { return bookingReference; }
    public Long getShowId() { return showId; }
    public Instant getExpiresAt() { return expiresAt; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public Status getStatus() { return status; }
}
