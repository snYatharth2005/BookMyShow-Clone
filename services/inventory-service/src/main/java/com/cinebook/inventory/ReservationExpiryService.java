package com.cinebook.inventory;

import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReservationExpiryService {
    private final JdbcTemplate jdbc;

    public ReservationExpiryService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional
    public int expireBatch() {
        List<UUID> expired = jdbc.queryForList("""
                WITH due AS (
                    SELECT id FROM reservations
                    WHERE status = 'HELD' AND expires_at <= now()
                    ORDER BY expires_at
                    LIMIT 500
                    FOR UPDATE SKIP LOCKED
                )
                UPDATE reservations r SET status = 'EXPIRED'
                FROM due WHERE r.id = due.id
                RETURNING r.id
                """, UUID.class);

        for (UUID id : expired) {
            jdbc.update("""
                    UPDATE show_seats
                    SET status = 'AVAILABLE', reservation_id = NULL, hold_expires_at = NULL
                    WHERE reservation_id = ? AND status = 'HELD' AND hold_expires_at <= now()
                    """, id);
        }
        return expired.size();
    }
}
