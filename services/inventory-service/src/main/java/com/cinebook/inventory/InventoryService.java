package com.cinebook.inventory;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class InventoryService {
    private final SeatRepository seats;
    private final ReservationRepository reservations;
    private final Clock clock;

    public InventoryService(SeatRepository seats, ReservationRepository reservations, Clock clock) {
        this.seats = seats;
        this.reservations = reservations;
        this.clock = clock;
    }

    public record SeatView(Long id, String rowLabel, int seatNumber, BigDecimal price, String status) { }
    public record HoldRequest(Long showId, List<Long> seatIds, UUID bookingReference) { }
    public record HoldView(UUID reservationId, UUID bookingReference, Instant expiresAt, BigDecimal totalAmount) { }

    @Transactional(readOnly = true)
    public List<SeatView> availability(Long showId) {
        Instant now = clock.instant();
        return seats.findByShowIdOrderByRowLabelAscSeatNumberAsc(showId).stream()
                .map(seat -> new SeatView(seat.getId(), seat.getRowLabel(), seat.getSeatNumber(),
                        seat.getPrice(), seat.isClaimable(now) ? "AVAILABLE" : seat.getStatus().name()))
                .toList();
    }

    @Transactional
    public HoldView hold(HoldRequest request) {
        if (request == null || request.showId() == null || request.bookingReference() == null ||
                request.seatIds() == null || request.seatIds().isEmpty() || request.seatIds().size() > 8 ||
                request.seatIds().stream().anyMatch(Objects::isNull) ||
                new HashSet<>(request.seatIds()).size() != request.seatIds().size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request 1-8 distinct seats, a show and a booking reference");
        }
        List<Long> ids = request.seatIds().stream().sorted().toList();
        UUID reference = request.bookingReference();
        reservations.lockBookingReference(reference.getMostSignificantBits() ^ reference.getLeastSignificantBits());
        Instant now = clock.instant();
        var prior = reservations.findByBookingReference(reference);
        if (prior.isPresent()) {
            Reservation existing = prior.get();
            List<Long> priorIds = seats.findByReservationIdOrderByIdAsc(existing.getId())
                    .stream().map(ShowSeat::getId).toList();
            if (existing.getShowId().equals(request.showId()) && priorIds.equals(ids) &&
                    existing.getStatus() == Reservation.Status.HELD && existing.getExpiresAt().isAfter(now)) {
                return new HoldView(existing.getId(), reference, existing.getExpiresAt(), existing.getTotalAmount());
            }
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Booking reference has a different or expired reservation");
        }

        List<ShowSeat> selected = seats.lockRequested(request.showId(), ids);
        if (selected.size() != ids.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Seats do not belong to this show");
        }
        if (selected.stream().anyMatch(seat -> !seat.isClaimable(now))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "One or more seats are unavailable");
        }

        UUID id = UUID.randomUUID();
        Instant expiry = now.plusSeconds(300);
        BigDecimal total = selected.stream().map(ShowSeat::getPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
        reservations.save(new Reservation(id, request.bookingReference(), request.showId(), expiry, total));
        selected.forEach(seat -> seat.hold(id, expiry));
        seats.saveAll(selected);
        return new HoldView(id, request.bookingReference(), expiry, total);
    }
}
