# Learning journal

This tracks topics discussed, not proof of mastery. Add the learner's own explanations and corrections after each exercise.

## Discussed before this repository session

- Why reliable backend state is required for ticket sales.
- Temporary and expiring reservations; browser closure is not authoritative.
- Payment-aware reservation windows, short database transactions, late payment handling, and idempotency.
- Introductory microservices and database-per-service concepts.

## Current topic

Requirements discovery and DDD vocabulary: domain, bounded context, aggregate, and ownership. CineBook distinguishes a physical seat, a show-specific sellable seat, a reservation, a booking, and a payment attempt. The learner asked for a deep explanation of the sold-seat layout-change scenario; replacement, consent, refund, and recovery were explored as proposals, not accepted policy. The next challenge is to decide the first product slice and explain ownership of movie versus show data.

## Next topics

Validate service boundaries and data contracts, then study PostgreSQL MVCC, transaction isolation, row locks, deadlocks, and concurrency tests across multiple application instances.

## 9 December 2026: implemented discovery and temporary holds

- **Catalog:** `Movie` is a JPA entity mapped to the local `movies` table. `MovieRepository` supplies queries for published rows. `MovieController` converts entities to response records so persistence shape does not become the public JSON contract. A draft movie returns 404. `@SpringBootApplication` activates auto-configuration and component scanning.
- **Cinema:** `Show` stores a scalar movie ID, not a cross-service JPA relationship. A `Clock` dependency makes the upcoming-show cutoff testable; `Instant` and PostgreSQL `TIMESTAMPTZ` keep storage independent of the user's display timezone. The frontend formats in `Asia/Kolkata` for this demo.
- **Inventory:** `InventoryService.hold` validates 1–8 distinct IDs, sorts them, locks the requested `show_seats` rows with `PESSIMISTIC_WRITE`, checks every seat, then writes a reservation and all selected seats in one local transaction. If a requested seat conflicts, Spring rolls back the transaction. `@Transactional` is applied through a Spring proxy when the controller calls the service; a self-call inside the same class would bypass that proxy. The transaction lasts only for the request, not five minutes. The expiry timestamp represents a business hold, not a database lock duration.
- **Frontend:** React components use `useEffect` to fetch, abort stale requests on cleanup, and render loading, error, and empty states. The seat page keeps selected IDs locally, shows an informational countdown, and sends a hold request. The server remains authoritative; a `409` causes the UI to refresh availability.
- **Alternatives:** Optimistic locking could reduce waiting when collisions are rare, but hot-show contention would require retries. Redis locks alone would not be sufficient authority for allocation. A gateway/BFF could compose movie and show data instead of two browser requests. None of these alternatives was implemented in this slice.
- **Known limits at this point in the build:** Unit/web tests, a sequential real PostgreSQL conflict check, and one contention run against two Inventory instances passed. Confirmation, payment, authenticated ownership, and load testing remained open. The following entry records later retry and expiry work.

## 9 December 2026: retry and expiry follow-up

- A caller may lose the HTTP response after Inventory commits. Retrying with the same booking reference now acquires a transaction-scoped PostgreSQL advisory lock, checks the existing reservation, and returns the same ID when show and seat IDs match and the hold is active. A different payload or expired hold returns 409. The unique database constraint remains a second guard. An alternative is insert-on-conflict plus a post-conflict lookup; advisory locking makes the serialized path explicit but adds a PostgreSQL-specific operation and possible extra waiting for unrelated hash collisions.
- Expired reservations are scanned in batches of 500 using `FOR UPDATE SKIP LOCKED`, then their still-owned held seats are released in the same transaction. A second service instance can skip rows another scheduler has locked. Availability already treats expired holds as claimable before cleanup, so the scheduler reconciles stored state rather than being the sole correctness mechanism.
- Four Inventory unit tests and two focused two-instance scripts passed. The retry script observed two 201 responses with one reservation ID and a 409 for a changed seat. A local database check found three expired reservations and 48 available seats after cleanup. These results do not establish load capacity or end-to-end purchase correctness.
