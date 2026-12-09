package com.cinebook.inventory;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservationRepository extends JpaRepository<Reservation, UUID> {
    Optional<Reservation> findByBookingReference(UUID bookingReference);

    // Serializes retries with the same reference across application instances.
    @Query(value = "SELECT 1 FROM (SELECT pg_advisory_xact_lock(:lockKey)) AS acquired", nativeQuery = true)
    int lockBookingReference(@Param("lockKey") long lockKey);
}
