package com.cinebook.inventory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {
    @Mock SeatRepository seats;
    @Mock ReservationRepository reservations;
    private final Instant now = Instant.parse("2026-12-09T10:00:00Z");
    private InventoryService service;

    @BeforeEach
    void setUp() {
        service = new InventoryService(seats, reservations, Clock.fixed(now, ZoneOffset.UTC));
    }

    @Test
    void rejectsEntireHoldWhenOneSeatIsUnavailable() {
        ShowSeat a1 = new ShowSeat(1L, "A", 1, new BigDecimal("220.00"));
        ShowSeat a2 = new ShowSeat(1L, "A", 2, new BigDecimal("220.00"));
        a2.hold(UUID.randomUUID(), now.plusSeconds(60));
        UUID bookingReference = UUID.randomUUID();
        when(seats.lockRequested(1L, List.of(1L, 2L))).thenReturn(List.of(a1, a2));

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.hold(new InventoryService.HoldRequest(1L, List.of(2L, 1L), bookingReference)));

        assertEquals(409, error.getStatusCode().value());
        assertEquals(ShowSeat.Status.AVAILABLE, a1.getStatus());
        verify(reservations, never()).save(any());
        verify(seats, never()).saveAll(any());
    }

    @Test
    void rejectsDuplicateSeatIdsBeforeLocking() {
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.hold(new InventoryService.HoldRequest(1L, List.of(1L, 1L), UUID.randomUUID())));
        assertEquals(400, error.getStatusCode().value());
        verify(seats, never()).lockRequested(any(), any());
    }

    @Test
    void exactRetryReturnsExistingHoldWithoutLockingSeatsAgain() {
        UUID id = UUID.randomUUID();
        UUID reference = UUID.randomUUID();
        Reservation existing = new Reservation(id, reference, 1L, now.plusSeconds(60), new BigDecimal("220.00"));
        ShowSeat seat = mock(ShowSeat.class);
        when(seat.getId()).thenReturn(7L);
        when(reservations.findByBookingReference(reference)).thenReturn(Optional.of(existing));
        when(seats.findByReservationIdOrderByIdAsc(id)).thenReturn(List.of(seat));

        var result = service.hold(new InventoryService.HoldRequest(1L, List.of(7L), reference));

        assertEquals(id, result.reservationId());
        verify(seats, never()).lockRequested(any(), any());
    }

    @Test
    void retryWithDifferentSeatsReturnsConflict() {
        UUID id = UUID.randomUUID();
        UUID reference = UUID.randomUUID();
        Reservation existing = new Reservation(id, reference, 1L, now.plusSeconds(60), new BigDecimal("220.00"));
        ShowSeat seat = mock(ShowSeat.class);
        when(seat.getId()).thenReturn(7L);
        when(reservations.findByBookingReference(reference)).thenReturn(Optional.of(existing));
        when(seats.findByReservationIdOrderByIdAsc(id)).thenReturn(List.of(seat));

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.hold(new InventoryService.HoldRequest(1L, List.of(8L), reference)));

        assertEquals(409, error.getStatusCode().value());
        verify(seats, never()).lockRequested(any(), any());
    }
}
