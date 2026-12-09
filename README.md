# CineBook

A movie-ticket booking system built with React, Spring Boot, and PostgreSQL. CineBook lets a visitor browse movies and showtimes, choose seats, and place a temporary hold while a booking request is recorded.

**Project status:** The browsing and seat-hold flow is implemented. A hold lasts five minutes; it is **not** a paid booking or a ticket. Payments, confirmed bookings, accounts, and production access controls are still in development.

## What I built

- A React interface for movie discovery, show selection, and seat selection.
- Four Spring Boot services: **Catalog** serves movies, **Cinema** serves showtimes, **Inventory** owns seat availability, and **Booking** records requests and coordinates holds.
- A separate PostgreSQL database and Flyway migration history for each service. Services share identifiers through APIs, not database tables.
- An all-or-nothing hold for up to eight seats. Inventory locks the requested seat rows in a database transaction so competing requests cannot both take the same seat.
- Retry handling for uncertain responses. Booking persists the request first, then calls Inventory with the booking ID as an idempotency key. An exact retry can recover the same active hold.
- Expiry handling: availability reads recognize expired holds, and a scheduled worker releases expired reservations in batches.

## Why these boundaries matter

Inventory is the authority for who holds a seat. Booking owns the customer-facing request and its state, but it cannot mark a seat as taken by editing Inventory's tables. This keeps the concurrency rule in one place, including when multiple Inventory instances run.

The hardest case tested so far is two Inventory instances receiving competing requests for the same seat. One request held it and the other received a conflict. A separate retry check returned the same reservation for the same booking reference. These are focused integration checks, not load-test results.

For the design decisions and unresolved failure cases, see [architecture](docs/ARCHITECTURE.md), [database ownership](docs/DATABASE.md), and the [decision records](docs/adr/).

## Run locally

Requires Docker Engine or Docker Desktop with Compose. Copy `.env.example` to `.env`, replace each placeholder with a local password, then run:

```bash
docker compose up -d
```

Open **http://localhost:5173**. The demo profile seeds fictional movies, shows, and seats on first database initialization. Show dates are relative to that initial seed, so an old volume may eventually show no upcoming screenings.

To run the service tests and frontend build separately:

```bash
cd services/catalog-service && mvn test
cd ../cinema-service && mvn test
cd ../inventory-service && mvn test
cd ../booking-service && mvn test
cd ../../frontend && npm ci && npm run build
```

## Current limits and next work

The Booking API has been exercised directly, but the latest browser-to-Booking proxy check ended with an interrupted response and needs investigation. The APIs are currently unauthenticated. Next work includes resolving that integration issue, securing service calls, and completing cancellation and confirmation rules. Payment integration is planned for a later phase.

See [current progress](docs/PROGRESS.md), the [roadmap](docs/ROADMAP.md), and the [API notes](docs/api/CURRENT_API.md) for the detailed state of the project.

CineBook is an independent project inspired by public ticket-booking experiences. It is not affiliated with BookMyShow.
