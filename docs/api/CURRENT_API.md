# Current demo API

**Status:** Implemented and locally exercised on 9 December 2026. These endpoints are demo contracts, not production APIs.

| Request | Response | Important behavior |
| --- | --- | --- |
| `GET /api/movies` | Array of movie DTOs | Only published movies; sorted by title |
| `GET /api/movies/{id}` | Movie DTO or 404 | Drafts are invisible to public clients |
| `GET /api/shows?movieId={id}` | Array of show DTOs | Only future starts, ordered by time; does not verify Catalog movie existence |
| `GET /api/inventory/shows/{id}/seats` | Array of seat DTOs | Expired holds appear available; no cleanup is required for the read |
| `POST /api/inventory/reservations` | 201 with reservation ID, expiry, total; 400 or 409 on error | Locks requested seats and holds all or none for five minutes |
| `POST /api/bookings` | 201 HELD, 202 PENDING/UNKNOWN, or 409 REJECTED | Requires UUID `Idempotency-Key`; persists intent before requesting Inventory hold |
| `GET /api/bookings/{id}` | Booking or 404 | Reads Booking's local state; no ticket is issued |

Inventory hold request: `{"showId":1,"seatIds":[1,2],"bookingReference":"a-new-uuid"}`. Booking now uses its own ID as that reference. An exact retry while the Inventory hold is active returns the same reservation; a changed payload or expired hold returns 409. Booking records an uncertain remote outcome as `UNKNOWN` and retries with the same key.

Booking request: `{"showId":1,"seatIds":[1,2],"customerEmail":"guest@example.test"}` with a UUID `Idempotency-Key` header. Its `HELD` response is a temporary reservation, not a confirmed ticket.

The API has no authentication, confirmation, cancellation, payment, or rate limiting. The UI labels holds as temporary and does not issue tickets.
