# ADR-002: Payment-aware reservations

**Status:** Accepted policy; detailed distributed design pending.

## Context and problem

A payment provider can still complete a payment near or after the local hold deadline. A local timeout cannot guarantee provider cancellation.

## Alternatives

- Never extend holds: simple, but creates more late-payment cases.
- Extend indefinitely during payment: risks inventory starvation.
- One bounded payment extension: limits both risks, with more state transitions.

## Decision and rationale

Separate reservation, inventory, booking, and payment states. Initial hold: five minutes. Valid payment initiation may extend once within a proposed seven-minute total maximum, using a controlled `PAYMENT_PENDING` reservation state. Keep provider calls outside database transactions. Verify and process webhooks idempotently. Late success must not displace another allocation; reconcile or refund unfulfilled success.

## Benefits, costs, and consequences

This creates a clearer payment window but requires explicit deadlines, retries, duplicate and out-of-order event handling, and refund recovery. These durations are CineBook policy proposals, not claims about BookMyShow.

## Future considerations

Define exact state transitions, event contracts, provider timeout behavior, and reconciliation tests before implementing payment.
