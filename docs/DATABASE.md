# Database design and ownership

**Status:** Catalog, Cinema, Inventory, and Booking each own an implemented PostgreSQL database and Flyway history. Payment schema remains proposed.

## Current prototype

The removed prototype's `backend/src/main/resources/db/migration/V1__init.sql` (Git commit `efe3aea`) created `movies`, `cinema_shows`, `show_seats`, `bookings`, and `booking_seats` in one PostgreSQL database. Local foreign keys crossed what would become Catalog, Cinema, Inventory, and Booking contexts. These foreign keys were valid for the prototype but cannot cross the proposed service databases.

The historical `show_seats` table had a unique `(show_id, row_label, seat_number)` constraint and hold status, token, and expiry fields. The former backend locked requested rows during a local transaction. This behavior was not verified with concurrency tests.

## Proposed ownership

| Data | Owner | Meaning |
| --- | --- | --- |
| Movie | Catalog | Discoverable film metadata |
| Theatre, screen, physical seat, scheduled show | Cinema | Venue layout and screening schedule |
| Show seat, reservation, confirmed allocation | Inventory | Sellable capacity and ownership for one show |
| Booking and its customer-facing items | Booking | Purchase workflow and history |
| Payment order, attempt, refund | Payment | Provider-facing financial workflow |

Each stateful service needs separate credentials, Flyway migrations, local constraints, indexes based on actual queries, retention rules, and tests. One PostgreSQL server may host separate logical databases for local development. A service stores external IDs or a deliberately maintained local snapshot, not another service's JPA entity. Contracts for creating inventory from show layouts and preserving sold-seat history are open design questions.

## Implemented schema

- `catalog_db.movies`: stable ID, unique slug, title, synopsis, language, positive duration, and publication state. Public reads filter to `PUBLISHED`.
- `cinema_db.shows`: show ID, external movie ID, cinema and screen names, and `starts_at` as `TIMESTAMPTZ`. `(movie_id, starts_at)` supports the upcoming-show query. The absence of a cross-database movie FK is intentional; validating and synchronizing a show with Catalog remains open.
- `inventory_db.show_seats`: show ID, unique `(show_id, row_label, seat_number)`, price, status, reservation ID, and hold expiry. `reservations` owns a unique booking reference, expiry, amount, and status. A local FK joins a seat to its reservation. Requested seat rows are locked in ID order inside one transaction.

- `booking_db.bookings` and `booking_seats`: Booking stores customer, show and seat IDs, state, reservation ID, expiry, and amount. It does not own seat availability.

Fictional seed migrations live in `db/demo` and are activated only by the `demo` profile. They assume show IDs 1–4 in Cinema match Inventory; this manual coupling is suitable only for a disposable demo. Expired holds display as available and can be reclaimed. Inventory has scheduled batch cleanup using `SKIP LOCKED`; Booking expires its local held records. There are no permanent seat confirmations or payments.

Before any migration, specify aggregate boundaries, keys, uniqueness and check constraints, indexing, query patterns, transaction scope, consistency guarantees, deletion, and retention. Avoid relying on a cleanup job as the sole way to recognize an expired reservation.
