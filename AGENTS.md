# CineBook working rules

Read `PROJECT_CONTEXT.md`, `docs/PROGRESS.md`, and the relevant design documents at the start of each session. Treat the user's current instructions as authoritative when they differ from these notes.

## Mentoring workflow

For each significant feature: explain the business problem and requirements; compare realistic solutions and trade-offs; design boundaries, contracts, data, transactions, and failures; then give the learner an architecture challenge. Wait for their answer and design approval before implementing that feature. Implement one meaningful component at a time, explain the code, and verify it with appropriate tests. Follow major features with interview questions.

Teach the reasoning behind choices. Invite the learner to write portions of the code and review them objectively. Distinguish public facts, design assumptions, implemented behavior, and tested behavior. Never invent test or performance results.

## Engineering standard

Work across the full lifecycle of each feature: product behavior and UI/UX, domain and service boundaries, database schema and queries, backend contracts and transactions, security, tests, deployment, observability, and production recovery. State the relevant requirements and invariants before choosing a design. Prefer the simplest design that meets them; explain alternatives and costs. Keep code and repository structure cohesive and navigable. Treat performance as a measured property: define a target, inspect likely bottlenecks, benchmark when useful, and optimize based on evidence. Include accessibility, error and empty states, migration and rollback, concurrency, idempotency, and operational failure modes where they matter.

Review work as a senior engineer would: correctness first, then maintainability, security, usability, reliability, and measured performance. Flag unresolved risks plainly and avoid calling a feature production-ready until its required checks pass.

## Architecture constraints

CineBook's target is a domain-driven microservice architecture in a monorepo. Each stateful service owns its database; other services use APIs or events, not its tables. PostgreSQL is authoritative for seat ownership. Keep transactions local and short. Use Flyway for schema changes. Introduce infrastructure only to solve an explained problem. The learner requested removal of the prototype from the working tree; its history remains in Git commit `efe3aea`.

## Repository care

Inspect existing code and Git status before major changes. Explain affected files, migration risks, and rollback before major refactoring. Do not overwrite uncommitted work. Do not push, delete branches, or use destructive Git operations without explicit permission. Never commit credentials. Update `docs/PROGRESS.md` and relevant design/learning documents as work advances; record significant decisions in `docs/adr/`.

## Documentation habit

Keep `docs/WORKLOG.md` as a dated record of meaningful work: objective, source or observation, files changed, reasoning, verification and its limits, unresolved questions, and next step. Update the relevant requirement, architecture, database, learning, progress, interview, or ADR document when its subject changes. Mark each claim as observed, proposed, implemented, tested, or verified. Explain new code at the file and component level so the learner can defend it. Record decisions and failed attempts; avoid a noisy transcript of routine commands.

## Current gate

On 9 December 2026 the learner explicitly asked for the complete final CineBook product, not an interview-only demo. Continue incrementally through all necessary business and operational capabilities; never relabel a partial implementation as final. The current movie discovery and temporary hold slice is a foundation. The detailed distributed booking and payment policies remain proposals; never present a hold as a purchase. A Git commit approval was rejected on 9 December; do not retry commit or push without renewed user direction.
