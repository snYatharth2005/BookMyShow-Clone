# CineBook

CineBook is a learning-first, BookMyShow-inspired ticket-booking project. The goal is to understand and defend each requirement, design decision, implementation line, and test result.

## Current state

The former prototype remains in Git commit `efe3aea`. The current development slice has four independent Spring Boot services and a React frontend. It supports movie discovery, upcoming show selection, seat availability, and temporary five-minute seat holds. **A hold is not a paid or confirmed booking.** The full product is still being built; Identity, payment, confirmation, and production hardening remain open.

## Run locally

Requires Docker Desktop or Docker Engine with Compose. Copy `.env.example` to `.env`, replace every placeholder with a unique local password, then run:

```bash
docker compose up -d
```

Open `http://localhost:5173`. Catalog runs on port `8081`, Cinema on `8082`, and Inventory on `8083`, and Booking on `8084`. The demo profile creates fictional movies, shows, and seats only when each database is first initialized. The shows are dated relative to that first initialization; an old demo volume will eventually have no upcoming shows. Database volumes persist across container restarts. Keep `.env` private.

For a clean local environment, stop the stack and deliberately remove its demo volume only after checking that it contains no data you need. The app does not require that operation for ordinary restarts.

## Verify

```bash
cd services/catalog-service && mvn test
cd ../cinema-service && mvn test
cd ../inventory-service && mvn test
cd ../booking-service && mvn test
cd ../../frontend && npm ci && npm run build
```

For the two-instance locking check, start a second Inventory instance on port `8084` against the same database, then run `python tests/integration/concurrent_hold.py http://localhost:8083 http://localhost:8084 1`. The script expects one `201`, one `409`, and a held seat.
The same-reference retry check is `python tests/integration/idempotent_hold.py http://localhost:8083 http://localhost:8084 1`. It expects two `201` responses containing the same reservation ID and a `409` for a mismatched retry.

The four services own separate PostgreSQL databases and Flyway histories. Compose uses local demo credentials from `.env`. The frontend uses Vite's development proxy to contact each service; a production gateway has not been built.

## API endpoints

| Service | Endpoint | Purpose |
| --- | --- | --- |
| Catalog | `GET /api/movies` | Published movies |
| Catalog | `GET /api/movies/{id}` | Published movie detail |
| Cinema | `GET /api/shows?movieId={id}` | Upcoming shows |
| Inventory | `GET /api/inventory/shows/{id}/seats` | Seat availability |
| Inventory | `POST /api/inventory/reservations` | Atomic temporary hold of 1–8 seats |
| Booking | `POST /api/bookings` | Persist intent and request a temporary hold with a UUID `Idempotency-Key` |
| Booking | `GET /api/bookings/{id}` | Read temporary booking state |

Example hold body: `{"showId":1,"seatIds":[1,2],"bookingReference":"a-new-uuid"}`. A conflicting request returns HTTP `409`. This public demo endpoint is **not suitable for production** until identity, booking orchestration, authorization, abuse controls, and payment-aware states are implemented.

Start with [PROJECT_CONTEXT.md](PROJECT_CONTEXT.md), [docs/PROGRESS.md](docs/PROGRESS.md), [docs/WORKLOG.md](docs/WORKLOG.md), and [docs/REQUIREMENTS.md](docs/REQUIREMENTS.md). Design and interview notes are in `docs/`.

This is an independent educational project, not affiliated with BookMyShow. We will use original branding, code, and appropriately licensed assets. Publicly visible product behavior is evidence for requirements; its private architecture is unknown.
