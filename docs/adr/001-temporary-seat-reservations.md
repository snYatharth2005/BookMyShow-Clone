# ADR-001: Temporary seat reservations

**Status:** Implemented for temporary holds and expiry reconciliation in Inventory; confirmation and payment transitions pending.

## Context and problem

A customer needs time to pay, but permanently allocating seats before payment wastes inventory. Closing a browser is not a reliable release signal.

## Alternatives

- Immediate permanent allocation: simple, but unpaid customers block seats.
- Hold until browser closes: cannot reliably detect closure or recover from crashes.
- Time-limited server-side reservation: adds expiry handling but bounds the hold.

## Decision and rationale

Use a configurable reservation, initially five minutes. Expired reservations become reclaimable even before cleanup runs. Use PostgreSQL row-level locking for competing requests and short transactions; never hold a transaction open for five minutes. Explicit cancellation may release a hold early when safe.

## Benefits, costs, and consequences

Customers get a payment window and inventory eventually returns. The current Inventory service implements five-minute holds, all-or-nothing seat claims, availability that recognizes expiry, and a bounded cleanup worker. Focused two-instance contention and retry checks passed. A final payment-aware state machine, confirmation, and broader concurrency/load evidence are still pending.

## Future considerations

Define reservation aggregate, clock semantics, cleanup, metrics, and tests across multiple service instances.
