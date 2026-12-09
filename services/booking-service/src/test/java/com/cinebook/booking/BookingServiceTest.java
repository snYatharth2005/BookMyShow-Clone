package com.cinebook.booking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {
    @Mock BookingStore store;
    @Mock InventoryClient inventory;
    @InjectMocks BookingService service;

    private final UUID id = UUID.randomUUID();
    private final BookingService.BookingRequest request =
            new BookingService.BookingRequest(1L, List.of(2L, 1L), "guest@example.com");

    @Test
    void persistsHoldResultAfterRemoteReservation() {
        var pending = booking("PENDING");
        var held = booking("HELD");
        var result = new InventoryClient.HoldResult(UUID.randomUUID(), id,
                Instant.parse("2026-12-09T10:05:00Z"), new BigDecimal("440.00"));
        when(store.createOrFind(id, "guest@example.com", 1L, List.of(1L, 2L))).thenReturn(pending);
        when(inventory.hold(id, 1L, List.of(1L, 2L))).thenReturn(result);
        when(store.find(id)).thenReturn(held);

        assertEquals("HELD", service.create(id, request).status());
        verify(store).markHeld(id, result);
    }

    @Test
    void unknownRemoteOutcomeRemainsRecoverable() {
        when(store.createOrFind(id, "guest@example.com", 1L, List.of(1L, 2L))).thenReturn(booking("PENDING"));
        when(inventory.hold(id, 1L, List.of(1L, 2L))).thenThrow(new ResourceAccessException("timeout"));
        when(store.find(id)).thenReturn(booking("UNKNOWN"));

        assertEquals("UNKNOWN", service.create(id, request).status());
        verify(store).markUnknown(id);
    }

    @Test
    void reusedKeyWithDifferentSeatsIsRejectedBeforeInventoryCall() {
        when(store.createOrFind(id, "guest@example.com", 1L, List.of(1L, 2L)))
                .thenReturn(new BookingStore.Booking(id, "guest@example.com", 1L,
                        List.of(3L), "HELD", null, null, null));

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.create(id, request));
        assertEquals(409, error.getStatusCode().value());
        verify(inventory, never()).hold(id, 1L, List.of(1L, 2L));
    }

    private BookingStore.Booking booking(String status) {
        return new BookingStore.Booking(id, "guest@example.com", 1L, List.of(1L, 2L),
                status, null, null, null);
    }
}
