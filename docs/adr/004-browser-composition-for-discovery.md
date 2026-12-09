# ADR-004: Browser composition for discovery demo

**Status:** Implemented interim decision, subject to revision when a gateway or backend-for-frontend is introduced.

## Context and problem

The movie detail page needs Catalog's title and Cinema's upcoming shows. The services own separate databases. Copying the title into Cinema creates synchronization work; joining tables across their databases breaks ownership.

## Alternatives

1. Browser fetches Catalog and Cinema separately: fewest moving parts, but two requests and partial-page errors are visible to the client.
2. Gateway or backend-for-frontend composes both responses: simpler browser contract, but an extra deployed component and timeout/caching policies.
3. Cinema maintains a movie summary projection from Catalog events: efficient local reads, but event delivery, replay, and stale-data recovery must be designed.

## Decision and rationale

For the first interview demo, the React detail page fetches both services through Vite's development proxy. Cinema stores only `movie_id`. This demonstrates data ownership without prematurely introducing an event bus.

## Benefits, costs, and consequences

Each service can be built and tested independently. The browser handles loading and failure for two calls. Cinema currently cannot verify that a referenced movie exists, and demo IDs are manually aligned. This is not a finished production integration.

## Future considerations

Define show-publication validation and decide whether a gateway/BFF or event-fed projection serves the complete product better. Measure request patterns before optimizing.
