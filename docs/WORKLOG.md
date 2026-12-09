# Work log

Use dated entries to preserve meaningful actions and why they were taken. This is a concise engineering record, not a command-by-command transcript.

## 28 November 2026 — Repository review and project memory

- Inspected the starter's React frontend, Spring Boot backend, Flyway schema, Docker Compose, and Git state. Found a single-backend prototype with demo showtime rendering and an unverified five-minute seat hold.
- Read the learner's complete project brief and created `AGENTS.md`, `PROJECT_CONTEXT.md`, and the initial documents in `docs/`.
- Kept proposed microservice boundaries distinct from implemented behavior. No application tests were run.

## 29 November 2026 — Learning-first reset and public product study

- At the learner's request, removed the tracked backend, frontend, and Docker Compose files from the working tree, along with generated `backend/target` and `frontend/node_modules` directories. The tracked prototype remains recoverable from Git commit `efe3aea`. No commit was created.
- Replaced the old setup README and updated project memory to state that no runnable application remains.
- Observed BookMyShow's public [homepage](https://in.bookmyshow.com/), [movie listing](https://in.bookmyshow.com/explore/movies?cat=MT), and [one movie detail page](https://in.bookmyshow.com/movies/mumbai/gunmaaster-g9/ET00452908). Recorded visible features in `REQUIREMENTS.md`. Checkout, seat selection, account flow, and mobile layout remain unobserved.
- No application tests were run. The next step is to map the movie-ticket journey and decide CineBook's initial scope before implementation.

## 29 November 2026 — Documentation practice

- The learner asked for thorough documentation of ongoing work. Added this work log and a standing documentation rule in `AGENTS.md`.
- Future entries will record decisions, changes, evidence, test outcomes, limitations, and open questions. Domain documents will be updated alongside the log.

## 29 November 2026 — Full-stack engineering standard

- The learner asked for senior-level attention to database, application, UI/UX, backend, architecture, production issues, organization, and optimization.
- Added a lifecycle-wide review standard to `AGENTS.md`. Performance claims will require targets and measurements; production readiness will require verification and operational review.
- No application code or test results changed in this session.

## 29 November 2026 — First learning and build session

- Re-read project context, progress, requirements, architecture, and learning notes. Confirmed there is no runnable application and that prototype deletions remain uncommitted.
- Reviewed the public movie listing and BookMyShow support articles about the booking journey, temporary seat blocking, and charged payments without confirmation. Their publication dates and limits are recorded in `REQUIREMENTS.md`; no private architecture was inferred.
- Proposed a small first product slice through real show listings, to exercise Catalog and Cinema ownership before introducing booking and payment failure paths. The slice and boundary are awaiting learner review. No implementation code or tests were added.

## 9 December 2026 — Interview demo implementation

- The learner asked to prioritize a completed interview project, explanations, alternatives, and a GitHub push; they have more than five days before the interview. The former learning gate was superseded for this implementation work.
- Added independent Catalog, Cinema, and Inventory Spring Boot services, each with its own database, credentials, Flyway schema, and demo-only seed location. Added a React/Vite movie, show, and seat-hold journey with original fictional data and graphics.
- Chose browser composition for Catalog and Cinema in the first slice; documented alternatives in ADR-004. Inventory uses PostgreSQL row locks and a single local transaction for all-or-nothing multi-seat holds.
- Tests: Catalog 2 passed, Cinema 1 passed, Inventory 2 passed. Inventory tests initially found a `List.of(...).contains(null)` bug in validation; changed it to a stream null check and reran successfully. Frontend production build passed. npm audit initially found five vulnerabilities in old pinned packages; updated Vite and React Router, then audit reported zero.
- Started Docker Compose locally. PostgreSQL created separate databases; Catalog returned three published movies, Cinema returned two future shows, Inventory returned 48 seats, and Vite proxies returned the same data. A real two-seat hold succeeded; an overlapping second hold returned 409 and left its nonconflicting requested seat available.
- Limits: no multi-instance concurrency test, confirmation, payment, identity, booking orchestration, or deployment. The demo reservation endpoint is unauthenticated and not production-ready. Demo IDs across Cinema and Inventory are manually coordinated.
- Added `tests/integration/concurrent_hold.py` and started a temporary second Inventory instance on port 8084 against the same PostgreSQL database. One run yielded exactly one 201 and one 409 for the same seat, with final state HELD. Stopped and removed the temporary container afterward. This is a focused contention check, not a load test.
- Moved fictional seed migrations into a `demo` profile and restarted all services; the existing databases validated the migrations and the frontend proxy still returned three movies, two shows, and 48 seats.
- Attempted visual browser QA in Microsoft Edge. Automatic approval review rejected computer control, so no browser screenshot or layout inspection was completed. The frontend production build and HTTP checks passed; visual QA remains unverified.
- Fetched `origin/main` and confirmed it matched the local base. Staged the demo and documentation after checking that `.env`, build outputs, and `node_modules` were ignored. The requested Git commit was rejected at the approval step, so no commit or GitHub push occurred. The changes remain local.

## 9 December 2026 — Final-product scope and idempotent holds

- The learner clarified that CineBook should become a complete final product, not an interview-only demo. Updated the project context and roadmap to retain full product completion gates.
- Identified lost HTTP responses after a committed hold as a correctness gap. Chose a PostgreSQL transaction-scoped advisory lock keyed by booking reference to serialize retries across instances, then return the existing hold only when the show and seat set match and the hold is still active. The database's unique booking reference remains a second guard.
- Added two unit tests for exact retries and conflicting payloads. Inventory now has four passing unit tests. A corrected local HTTP check returned the same reservation ID twice for an exact retry. An earlier diagnostic request sent an invalid payload because the test command failed to select a seat; it returned 400. No production load claim is made.
- Payment account availability is being checked. No keys should be placed in chat or Git.
- The learner chose to defer Razorpay integration to the next phase. Core booking and inventory lifecycle work will proceed first; a temporary hold must continue to be labeled as unconfirmed.
- Added transaction-scoped advisory locking for booking-reference retries. Four Inventory unit tests passed. A corrected local HTTP retry returned the same reservation ID; a two-instance script returned 201/201 with the same ID and 409 for a mismatched seat request.
- Added a scheduled expiry worker that processes up to 500 reservations per transaction with PostgreSQL `SKIP LOCKED`. On the local database, three prior holds became EXPIRED and all 48 show seats were AVAILABLE. The second temporary Inventory container was removed after testing.

## 9 December 2026 — Booking coordination foundation

- **Implemented:** Added a Booking service with its own PostgreSQL database and Flyway migration. It stores booking intent and requested seats before calling Inventory, forwards its UUID as the Inventory booking reference, and records HELD, REJECTED, or UNKNOWN. A scheduled worker retries unresolved requests with the same key and expires local held records.
- **Implemented:** Changed the React seat flow to call Booking with an idempotency key and guest email. Payment and ticket confirmation remain deferred; HELD is temporary.
- **Tested earlier in this session:** Three Booking unit tests, frontend production build, and a direct local Booking HTTP hold/retry succeeded. Inventory's two-instance retry check succeeded. The new 404 mapping for a missing booking ID has not yet passed a completed rerun.
- **Observed limitation:** A fresh frontend-proxy end-to-end request ended prematurely despite running containers and startup logs showing application startup. The local Java test rerun stalled and was interrupted. Neither check is counted as passed. Browser visual QA remains blocked by automatic approval review.
- **Next:** Diagnose proxy HTTP response, rerun Booking tests and missing-ID check, then continue booking lifecycle and security work. Git commit/push remain paused after approval was rejected.

## 9 December 2026 — Recruiter-facing README

- **Objective:** Replace the process-heavy README with a short project overview suitable for a recruiter.
- **Source:** Reviewed the implemented services, frontend package, architecture notes, and current progress. No application behavior changed.
- **Changed:** `README.md` now leads with the user journey, implemented service boundaries, concurrency and retry decisions, a minimal local run path, and honest current limits. Detailed design and API notes remain linked.
- **Verification:** Checked the Markdown diff and links locally. No runtime test was needed for this documentation-only edit.
- **Next:** Resolve the frontend proxy integration issue and continue the booking lifecycle.
