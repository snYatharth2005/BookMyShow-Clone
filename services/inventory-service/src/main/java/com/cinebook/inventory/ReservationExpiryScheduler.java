package com.cinebook.inventory;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ReservationExpiryScheduler {
    private final ReservationExpiryService expiry;

    public ReservationExpiryScheduler(ReservationExpiryService expiry) {
        this.expiry = expiry;
    }

    @Scheduled(fixedDelayString = "${inventory.expiry-scan-delay-ms:60000}")
    public void run() {
        expiry.expireBatch();
    }
}
