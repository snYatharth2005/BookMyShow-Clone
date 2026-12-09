package com.cinebook.booking;

import java.math.BigDecimal;
import java.net.http.HttpClient;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class InventoryClient {
    private final RestClient client;

    public InventoryClient(@Value("${inventory.base-url:http://localhost:8083}") String baseUrl) {
        var factory = new JdkClientHttpRequestFactory(HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(2)).build());
        factory.setReadTimeout(Duration.ofSeconds(5));
        this.client = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }

    public record HoldCommand(Long showId, List<Long> seatIds, UUID bookingReference) { }
    public record HoldResult(UUID reservationId, UUID bookingReference, Instant expiresAt, BigDecimal totalAmount) { }

    public HoldResult hold(UUID bookingId, Long showId, List<Long> seatIds) {
        return client.post().uri("/api/inventory/reservations")
                .body(new HoldCommand(showId, seatIds, bookingId))
                .retrieve().body(HoldResult.class);
    }
}
