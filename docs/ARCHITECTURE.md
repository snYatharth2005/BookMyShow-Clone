# Architecture

**Status:** Catalog, Cinema, Inventory, Booking, and the React frontend have an implemented temporary-hold slice. Payment, Identity, Notification, and Gateway remain proposed. Booking does not confirm purchases.

## Bounded-context proposal

| Context | Owns | Does not own |
| --- | --- | --- |
| Identity | Accounts, credentials, roles, tokens | Bookings |
| Catalog | Movies and discovery metadata | Show schedule |
| Cinema | Venues, screens, physical seats, shows | Reservation state |
| Inventory | Show-specific seats, availability, reservations, allocation | Customer booking lifecycle |
| Booking | Booking lifecycle and orchestration | Authoritative seat ownership, payment provider state |
| Payment | Payment orders, attempts, verification, refunds | Seats |
| Notification | Delivery and deduplication records | Booking truth |
| Gateway | Routing and cross-cutting edge controls | Domain decisions |

These boundaries require validation through use cases and invariants. In particular, the contract for publishing a Cinema show's seat layout to Inventory and handling later layout changes remains open.

Currently the browser reads movie details from Catalog and shows from Cinema. Cinema stores only the movie ID; it does not read Catalog's database or copy the title. This avoids synchronization for the demo, at the cost of two browser requests and no cross-service existence guarantee. Demo seed IDs are coordinated manually and must be replaced with a real show-publication contract.

```mermaid
flowchart LR
  UI[React client] --> GW[API Gateway]
  GW --> ID[Identity]
  GW --> CA[Catalog]
  GW --> CI[Cinema]
  GW --> BO[Booking]
  GW --> IN[Inventory]
  BO -->|reservation and allocation commands| IN
  BO -->|payment workflow| PA[Payment]
  CI -->|show and layout contract| IN
  BO -.->|outcome event, proposed| NO[Notification]
```

The three implemented services each have their own database, credentials, and Flyway history in one local PostgreSQL instance. Cross-service references are scalar IDs, never foreign keys across databases. Booking orchestration, reliable events, and recovery contracts are not implemented.

## Distributed booking design questions

The proposed coordinator is Booking, with Inventory as the sole authority for seat allocation. Payment success cannot imply booking success. Design must cover expired holds, duplicate and late webhooks, unknown outcomes after timeouts, service crashes, event publication gaps, and refunds. Do not claim end-to-end exactly-once processing.

## Incremental rebuild

The former prototype is available in Git commit `efe3aea` as a historical reference. The new services are independently buildable in `services/`. The next boundary is Booking-to-Inventory. Before payment, define idempotent confirmation, expiry reconciliation, compensation, and ownership of ticket history.
