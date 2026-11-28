# CineBook — Spring Boot + React ticket-booking starter

**Portfolio-learning project. Not affiliated with BookMyShow.** All film titles, ratings, theatres and showtimes in this starter are fictional/demo data. Photos are served from Unsplash; replace with licensed original artwork for production.

## Included now (Milestone 1)

- Responsive movie discovery UI: navbar, search, hero, posters, movie details
- Cinema/showtime selection UI
- Interactive seat map with row/seat selection and pricing
- Spring Boot 3 + Java 21 REST API
- PostgreSQL schema seeded through Flyway
- Real transactional 5-minute seat holds using PostgreSQL row locks (`PESSIMISTIC_WRITE`)
- Basic validation and HTTP `409 Conflict` for unavailable seats
- Docker Compose for frontend, backend and database

**Not yet implemented:** sign-in/JWT, Razorpay, real showtime date filtering, completed purchases, Redis/Kafka, background expiration cleanup, notifications, admin panel, tests, production hardening. Seat holds are *not* confirmed purchases. This starter has intentionally no public endpoint that marks a booking as paid.

## Start with Docker

Requires Docker Desktop / Docker Engine with Compose.

```bash
docker compose up --build
```

- Frontend: http://localhost:5173
- Backend: http://localhost:8080/api/movies
- Health: http://localhost:8080/actuator/health

The first backend start may download Maven dependencies. The frontend proxies `/api` to the backend when run locally. If your environment runs Vite in Docker, ensure `/api` is routed to the backend service (see the note below).

**Docker proxy note:** Vite's default proxy targets `localhost:8080` for local development. Inside the frontend Docker container, `localhost` refers to that container, not the backend. Set the proxy target to `http://backend:8080` when using full Docker Compose. The provided Vite config can be updated to use `process.env.API_PROXY_TARGET || 'http://localhost:8080'` and the frontend service set `API_PROXY_TARGET=http://backend:8080` (implemented in this project).

## Alternative local development

Start just PostgreSQL:
```bash
docker compose up -d postgres
```
Run backend with Java 21 + Maven:
```bash
cd backend
mvn spring-boot:run
```
Run frontend with Node 20+:
```bash
cd frontend
npm install
npm run dev
```

## REST endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/movies` | List movies |
| GET | `/api/movies/{movieId}/shows` | List show records |
| GET | `/api/shows/{id}/seats` | Seat availability |
| POST | `/api/bookings/hold` | Atomically reserve 1–8 seats for 5 minutes |

Hold request:
```json
{"showId":1,"seatIds":[1,2],"customerEmail":"demo@example.com"}
```

The database serializes competing transactions with row locks so both cannot hold the same seat. Expired holds are displayed as available and can be claimed by a subsequent transaction; the periodic cleanup and booking-state reconciliation are follow-up work.

## Next milestone

1. Correct showtime/date filtering and cinema catalog endpoints (remove demo placeholders).
2. User accounts, JWT security, and associate holds with authenticated users.
3. Idempotent booking API, expiry reconciliation, Razorpay test payment + verified webhooks.
4. Redis caching, event-driven notifications, concurrency integration tests and load tests.
5. Admin CRUD, observability and deployment.

## Database structure

`movies → cinema_shows → show_seats`; `bookings → booking_seats → show_seats`.

See `backend/src/main/resources/db/migration/V1__init.sql`.
