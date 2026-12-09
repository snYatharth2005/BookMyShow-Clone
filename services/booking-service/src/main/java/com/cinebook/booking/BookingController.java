package com.cinebook.booking;

import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    private final BookingService bookings;

    public BookingController(BookingService bookings) {
        this.bookings = bookings;
    }

    @PostMapping
    public ResponseEntity<BookingStore.Booking> create(@RequestHeader("Idempotency-Key") UUID key,
                                                        @RequestBody BookingService.BookingRequest request) {
        var booking = bookings.create(key, request);
        HttpStatus status = switch (booking.status()) {
            case "HELD" -> HttpStatus.CREATED;
            case "REJECTED" -> HttpStatus.CONFLICT;
            default -> HttpStatus.ACCEPTED;
        };
        return ResponseEntity.status(status).body(booking);
    }

    @GetMapping("/{id}")
    public BookingStore.Booking get(@PathVariable UUID id) {
        return bookings.find(id);
    }
}
