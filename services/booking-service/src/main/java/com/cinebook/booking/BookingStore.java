package com.cinebook.booking;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Repository
public class BookingStore {
    private final JdbcTemplate jdbc;

    public BookingStore(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public record Booking(UUID id, String customerEmail, Long showId, List<Long> seatIds,
                          String status, UUID reservationId, Instant expiresAt, BigDecimal totalAmount) { }

    @Transactional
    public Booking createOrFind(UUID id, String email, Long showId, List<Long> seatIds) {
        int inserted = jdbc.update("""
                INSERT INTO bookings (id, customer_email, show_id, status)
                VALUES (?, ?, ?, 'PENDING') ON CONFLICT (id) DO NOTHING
                """, id, email, showId);
        if (inserted == 1) {
            for (Long seatId : seatIds) {
                jdbc.update("INSERT INTO booking_seats (booking_id, seat_id) VALUES (?, ?)", id, seatId);
            }
        }
        return find(id);
    }

    public Booking find(UUID id) {
        try {
            return jdbc.queryForObject("""
                SELECT id, customer_email, show_id, status, reservation_id, hold_expires_at, total_amount
                FROM bookings WHERE id = ?
                """, (rs, row) -> {
                    Timestamp expiry = rs.getTimestamp("hold_expires_at");
                    List<Long> seatIds = jdbc.query("SELECT seat_id FROM booking_seats WHERE booking_id = ? ORDER BY seat_id",
                            (seat, index) -> seat.getLong(1), id);
                    return new Booking(rs.getObject("id", UUID.class), rs.getString("customer_email"),
                            rs.getLong("show_id"), seatIds, rs.getString("status"),
                            rs.getObject("reservation_id", UUID.class),
                            expiry == null ? null : expiry.toInstant(), rs.getBigDecimal("total_amount"));
                }, id);
        } catch (EmptyResultDataAccessException missing) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found");
        }
    }

    public void markHeld(UUID id, InventoryClient.HoldResult result) {
        jdbc.update("""
                UPDATE bookings SET status = 'HELD', reservation_id = ?, hold_expires_at = ?,
                    total_amount = ?, updated_at = now()
                WHERE id = ? AND status IN ('PENDING', 'UNKNOWN')
                """, result.reservationId(), Timestamp.from(result.expiresAt()), result.totalAmount(), id);
    }

    public void markRejected(UUID id) {
        jdbc.update("UPDATE bookings SET status = 'REJECTED', updated_at = now() WHERE id = ? AND status IN ('PENDING', 'UNKNOWN')", id);
    }

    public void markUnknown(UUID id) {
        jdbc.update("UPDATE bookings SET status = 'UNKNOWN', updated_at = now() WHERE id = ? AND status = 'PENDING'", id);
    }

    public int expireHeld() {
        return jdbc.update("UPDATE bookings SET status = 'EXPIRED', updated_at = now() WHERE status = 'HELD' AND hold_expires_at <= now()");
    }

    public List<UUID> unresolvedIds() {
        return jdbc.query("SELECT id FROM bookings WHERE status IN ('PENDING', 'UNKNOWN') ORDER BY updated_at LIMIT 100",
                (rs, row) -> rs.getObject(1, UUID.class));
    }
}
