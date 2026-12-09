# ADR-003: Domain-driven microservices

**Status:** Accepted direction; boundaries under review.

## Context and problem

The starter combines movie, cinema, inventory, and booking data in one Spring Boot application and database. The project goal is to learn independently deployable, domain-driven services and distributed booking reliability.

## Alternatives

- Continue the single backend: simpler transactions and operations, but does not meet the stated microservice learning goal.
- Split by technical layer or table: creates chatty services without clear business ownership.
- Split by validated bounded contexts: enables independent ownership but adds network and consistency failures.

## Decision and rationale

Use a monorepo with incrementally introduced, independently buildable services and database-per-stateful-service ownership. The proposed Identity, Catalog, Cinema, Inventory, Booking, Payment, and Notification contexts require DDD validation. Booking orchestration, outbox, and inbox are proposed mechanisms to assess against the detailed workflow.

## Benefits, costs, and consequences

Clear ownership supports independent scaling and focused rules. Distributed operations need idempotency, recovery, observability, and explicit contracts. No Spring `@Transactional` boundary spans independent databases. Preserve the prototype while extracting services in reviewed increments.

## Future considerations

Resolve the sold-seat layout-change challenge, establish contracts and migration order, and document subsequent boundary decisions before implementing services.
