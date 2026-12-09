CREATE TABLE bookings (
    id UUID PRIMARY KEY,
    customer_email VARCHAR(254) NOT NULL,
    show_id BIGINT NOT NULL,
    status VARCHAR(16) NOT NULL CHECK (status IN ('PENDING', 'HELD', 'UNKNOWN', 'REJECTED', 'EXPIRED')),
    reservation_id UUID,
    hold_expires_at TIMESTAMPTZ,
    total_amount NUMERIC(12,2),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE booking_seats (
    booking_id UUID NOT NULL REFERENCES bookings(id),
    seat_id BIGINT NOT NULL,
    PRIMARY KEY (booking_id, seat_id)
);

CREATE INDEX idx_bookings_reconcile ON bookings (status, updated_at)
WHERE status IN ('PENDING', 'UNKNOWN');
