# CineBook project context

## Purpose

CineBook is a BookMyShow-inspired, independently built portfolio and apprenticeship project for a 2026 B.Tech graduate pursuing an SDE role. The aim is to learn to design, implement, debug, scale, and explain a production-oriented ticket-booking system. It is not a claim about BookMyShow's private architecture or an affiliated product.

The full user-supplied brief is in the conversation attachment titled `Pasted text.txt` (28 November 2026). This file is a durable working summary of that brief, not a replacement for it.

## Target stack and approach

Java 21, Spring Boot, Spring Data JPA, Spring Security, Maven, React, JavaScript, Vite, Tailwind CSS, PostgreSQL, Flyway, Docker Compose. Consider Redis, Kafka, outbox/inbox, SAGA orchestration, gateway, resilience, observability, Razorpay test mode, and load testing when their use is justified. Verify dependency compatibility before adopting new versions.

Use a monorepo of independently buildable and deployable services. Proposed contexts are Identity, Catalog, Cinema, Inventory, Booking, Payment, and Notification, with an API Gateway. These are subject to DDD review. Each stateful service owns its data; no cross-service JPA links, foreign keys, or table reads.

## Core invariants and prior decisions

- PostgreSQL is authoritative for show-seat ownership. Reserve multiple requested seats atomically or reject the whole request. A Java `synchronized` method cannot protect multiple service instances.
- Temporary reservations initially last five minutes. Closing a browser does not release them. Availability must account for expiration even if cleanup has not run. Database transactions remain short.
- A valid payment initiation may extend a reservation once, with a proposed seven-minute maximum total duration and a controlled `PAYMENT_PENDING` state. External gateway calls happen outside database transactions.
- Payment success and seat confirmation are distinct. Verify and deduplicate webhooks. Late successful payments cannot displace another allocation; use reconciliation and refund where required.
- Microservices supersede the earlier modular monolith proposal. The distributed booking workflow and contracts still need detailed design.

See `docs/adr/` for decision records and their current status.

## Teaching sequence

1. Requirements and public product analysis.
2. DDD, bounded contexts, service boundaries, and data ownership (**current**).
3. Low-level domain, database, API, event, transaction, and failure design.
4. Incremental foundation and service implementation.
5. Concurrency-safe inventory, distributed booking, payment, event reliability, frontend integration, operations, and portfolio evidence.

For each feature, discuss the problem, alternatives, trade-offs, design, and failure cases; challenge the learner; wait for their response and design approval; then implement, explain, test, and review interview questions.

## Current repository

On 29 November 2026, the learner requested removal of the prototype code to rebuild from scratch. The previous prototype is preserved in Git commit `efe3aea`. On 9 December 2026, the learner requested a complete final product rather than an interview-only demo. Catalog, Cinema, Inventory, and React currently cover browsing through temporary seat holds, not confirmed purchases. The full product goal remains active. See `docs/PROGRESS.md` for exact verification and gaps.
