package com.cinebook.booking;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BookingService {
    private final BookingStore store;
    private final InventoryClient inventory;

    public BookingService(BookingStore store, InventoryClient inventory) {
        this.store = store;
        this.inventory = inventory;
    }

    public record BookingRequest(Long showId, List<Long> seatIds, String customerEmail) { }

    public BookingStore.Booking create(UUID key, BookingRequest request) {
        if (key == null || request == null || request.showId() == null ||
                request.seatIds() == null || request.seatIds().isEmpty() || request.seatIds().size() > 8 ||
                request.seatIds().stream().anyMatch(Objects::isNull) ||
                new HashSet<>(request.seatIds()).size() != request.seatIds().size() ||
                request.customerEmail() == null ||
                !request.customerEmail().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid booking hold request");
        }

        List<Long> ids = request.seatIds().stream().sorted().toList();
        BookingStore.Booking booking = store.createOrFind(key, request.customerEmail(), request.showId(), ids);
        if (!booking.customerEmail().equals(request.customerEmail()) ||
                !booking.showId().equals(request.showId()) || !booking.seatIds().equals(ids)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Idempotency key belongs to another request");
        }
        if (!booking.status().equals("PENDING") && !booking.status().equals("UNKNOWN")) return booking;

        // The remote call happens outside a Booking database transaction.
        try {
            store.markHeld(key, inventory.hold(key, request.showId(), ids));
        } catch (RestClientResponseException error) {
            if (error.getStatusCode().value() == 409 || error.getStatusCode().value() == 400) {
                store.markRejected(key);
            } else {
                store.markUnknown(key);
            }
        } catch (RuntimeException error) {
            store.markUnknown(key);
        }
        return store.find(key);
    }

    public BookingStore.Booking find(UUID id) {
        return store.find(id);
    }
}
