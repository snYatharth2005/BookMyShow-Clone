# Path to a final CineBook product

**Status:** Plan, not a claim of completion. Updated 9 December 2026.

The current runnable slice covers discovery, show lookup, seat availability, and temporary holds. A final product requires a verified purchase lifecycle and operational controls. Work should advance in dependency order and each phase should meet its exit gate before being called complete.

| Phase | Deliverable | Exit gate |
| --- | --- | --- |
| 1. Inventory reliability | Idempotent reservation and lookup, expiry reconciliation, cancellation, confirmation transition, multi-instance tests | No double allocation under concurrent tests; retries and expiry have defined outcomes |
| 2. Booking orchestration | Booking service/database, durable state machine, compensation and recovery | Lost responses and service restarts reconcile to a truthful booking state |
| 3. Identity and security | Registration/sign-in, password hashing, roles, ownership checks, internal service authentication, rate limits | Unauthorized callers cannot reserve, view, or alter another user's booking |
| 4. Payment (next phase per learner) | Razorpay test adapter, signed webhook verification, idempotent event processing, refunds and reconciliation | Duplicate, late, and out-of-order payments cannot create duplicate tickets or lose money silently |
| 5. Customer experience | Complete responsive discovery, booking summary, checkout, ticket, account/history and error flows | End-to-end accessible journey verified on desktop and mobile |
| 6. Cinema and catalog operations | Admin CRUD, scheduling, physical layouts, show publication to Inventory | No manual matching of IDs across services; layout changes preserve sold-seat history |
| 7. Operations | Gateway, outbox/inbox where needed, tracing, metrics, logging, CI/CD, deployment, backup and recovery | Deployment, health, alerts, rollback, and restore exercised |
| 8. Evidence | Integration, concurrency, security, and load tests; architecture and interview case studies | Published measurements and reproducible tests, with known limits documented |

The learner asked to build the core project first and add the payment gateway in the next phase. The full project is not finished until the relevant gates pass, including payment. Any payment-provider credentials must remain outside Git. GitHub publishing is currently pending because the requested commit was rejected at the approval step.
