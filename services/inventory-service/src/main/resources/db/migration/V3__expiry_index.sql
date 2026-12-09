CREATE INDEX idx_reservations_due ON reservations (expires_at)
WHERE status = 'HELD';
