package com.cinebook.booking;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class BookingReconciler {
    private final BookingStore store;
    private final BookingService bookings;

    public BookingReconciler(BookingStore store, BookingService bookings) {
        this.store = store;
        this.bookings = bookings;
    }

    @Scheduled(fixedDelayString = "${booking.reconcile-delay-ms:30000}")
    public void run() {
        store.expireHeld();
        for (var id : store.unresolvedIds()) {
            var pending = store.find(id);
            bookings.create(id, new BookingService.BookingRequest(
                    pending.showId(), pending.seatIds(), pending.customerEmail()));
        }
    }
}
