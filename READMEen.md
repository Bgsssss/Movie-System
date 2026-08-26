# 🎬 Movie Reservation System

A backend REST API for browsing movies, booking showtimes, and reserving
seats in real time — built with **Spring Boot**, **PostgreSQL**, and
**Redis**. Seat holds use a Redis distributed lock so two users can never
double-book the same seat, and unpaid reservations automatically expire
and release their seats after a fixed hold window.

> 📄 **The full API contract lives in [`openapi.yaml`](./openapi.yaml)**
> at the repo root (OpenAPI 3.0) — it covers every endpoint, request/
> response schemas, required roles, and per-endpoint error examples.
> Import it into Postman/Insomnia or open it in
> [Swagger Editor](https://editor.swagger.io/) to explore the API
> interactively without running the server.

---

## Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Architecture Highlights](#architecture-highlights)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
  - [Prerequisites](#prerequisites)
  - [Environment Variables](#environment-variables)
  - [Run with Docker Compose](#run-with-docker-compose)
  - [Run the Application](#run-the-application)
- [API Documentation](#api-documentation)
  - [Authentication](#authentication)
  - [Roles & Access Control](#roles--access-control)
  - [Endpoint Overview](#endpoint-overview)
  - [Error Response Format](#error-response-format)
- [Reservation Lifecycle](#reservation-lifecycle)
- [Testing](#testing)
- [Known Gaps / Roadmap](#known-gaps--roadmap)
- [License](#license)

---

## Features

- 🔐 JWT authentication (RS256, access + refresh token) with role-based
  access control (`USER`, `ADMIN`, `SUPER_ADMIN`)
- 🎞️ Movie catalog with search/filter by title, genre, and language
- 🏟️ Theater & seat management (row/column layout, seat type pricing)
- 🕐 Showtime scheduling with conflict detection per theater
- 🎟️ Seat reservation with a short-lived Redis lock to prevent double
  booking, and automatic expiration of unpaid reservations
- 💳 Payment flow tied to reservation status
- 📊 Admin dashboard: revenue, occupancy, and top-movie analytics
- 🌱 Auto-bootstraps a `SUPER_ADMIN` account on first startup

## Tech Stack

| Layer | Technology |
|---|---|
| Language / Runtime | Java 21 |
| Framework | Spring Boot 4.0.6 (Web MVC, Validation, Security, Data JPA) |
| Database | PostgreSQL 17 |
| Cache / Distributed Lock | Redis |
| Auth | JJWT 0.12.6 (RSA-signed JWT), Spring Security |
| API Docs | springdoc-openapi (OpenAPI 3 / Swagger UI) |
| Build Tool | Maven (via `mvnw`) |
| ORM | Hibernate / Spring Data JPA |

## Architecture Highlights

- **Seat locking** — `ReservationSeatLockService` uses
  `SETNX key value EX <ttl>` in Redis to acquire a per-seat lock
  (`reservation-seat-lock:{showtimeId}:{seatId}`) for **15 minutes**,
  and releases it with an atomic Lua `GET`+`DEL` script so a lock can
  only be released by the user who holds it.
- **Reservation expiration** — `ReservationExpirationScheduler` runs
  every 60 seconds, finds `PENDING` reservations past their
  `expiresAt`, marks them `EXPIRED`, releases the associated Redis
  locks, and publishes a `SEAT_RELEASED` event so seats become
  bookable again automatically — no manual cleanup needed.
- **JWT via RSA key pair** — access/refresh tokens are signed with an
  RSA private key and verified with the matching public key
  (`src/main/resources/keys/local-only/*.pem`), rather than a shared
  HMAC secret.
- **Bootstrapped super admin** — `SuperAdminBootstrapRunner` creates
  the initial `SUPER_ADMIN` account from environment variables on
  application startup, so there's always a way into the admin API
  without a manual DB insert.
- **Centralized error handling** — `GlobalExceptionHandler` +
  `BusinessException` + `ErrorCode` produce a consistent JSON error
  shape (`code`, `message`, `status`, `timestamp`) across the entire
  API — see [Error Response Format](#error-response-format).

## Project Structure

```
src/main/java/Zedd/movie/
├── CommandLineRunner/     # Startup tasks (super admin bootstrap)
├── common/                # Shared response wrappers, paging, etc.
├── config/                # Spring configuration (Redis, OpenAPI, etc.)
├── enums/                 # Domain enums (Role, MovieGenre, SeatType, ...)
├── exception/             # GlobalExceptionHandler, ErrorCode, BusinessException
├── models/
│   ├── auth/              # Login, register, refresh
│   ├── dashboard/         # Admin analytics
│   ├── movie/             # Movie CRUD + search
│   ├── payment/           # Payment creation & processing
│   ├── reservation/       # Reservation, seat locking, expiration events
│   ├── seat/               # Seat CRUD per theater
│   ├── showtimes/         # Showtime CRUD + queries
│   ├── theater/           # Theater CRUD
│   └── user/               # Profile, password, activation
├── scheduler/             # ReservationExpirationScheduler
├── security/               # JwtService, JwtFilter, SecurityConfig, KeyUtils
└── validation/             # Custom bean validation (e.g. disposable email)
```

Each domain package under `models/` follows the same pattern:
`Controller → Service (interface) → ServiceImpl (impl/) → Repository`,
with request/response DTOs split into `req/` and `res/` subfolders.

## Getting Started

### Prerequisites

- Java 21+
- Maven (or use the bundled `./mvnw`)
- Docker & Docker Compose (for PostgreSQL + Redis)

### Environment Variables

The app reads configuration from environment variables (optionally via
a `.env` file at the project root — see `spring.config.import` in
`application.yaml`). Create a `.env` file with:

```env
# Database
DB_URL=localhost
DB_PORT=5432
DB_NAME=movie_app
DB_USERNAME=username
DB_PASSWORD=password

# Redis
REDIS_URL=localhost
REDIS_PORT=6379

# Bootstrapped SUPER_ADMIN account (created on first startup)
SUPER_ADMIN_EMAIL=admin@mail.com
SUPER_ADMIN_PASSWORD=ChangeMe1!_
SUPER_ADMIN_FIRST_NAME=Super
SUPER_ADMIN_LAST_NAME=Admin
SUPER_ADMIN_PHONE=+6281234567890
```

> 🔑 JWT signing keys are read from
> `src/main/resources/keys/local-only/private_key.pem` and
> `public_key.pem`. The bundled keys are for **local development
> only** — generate and swap in your own RSA key pair before deploying
> anywhere else, and never commit real keys to the repo.

> ⏱️ Access/refresh token TTLs are configured in `application.yaml`
> under `app.security.jwt` (defaults: 24h access / 7d refresh for
> local testing — the config comment itself recommends ~15 minutes
> for production).

### Run with Docker Compose

Spin up PostgreSQL and Redis:

```bash
docker compose up -d
```

This starts:
- `postgres` on `localhost:5432` (db: `movie_app`)
- `redis` on `localhost:6379`

### Run the Application

```bash
./mvnw spring-boot:run
```

The API will be available at `http://localhost:8080`.

## API Documentation

The full API contract is described in [`openapi.yaml`](./openapi.yaml)
(OpenAPI 3.0). If `springdoc-openapi` is enabled, an interactive
Swagger UI is also available once the app is running, typically at:

```
http://localhost:8080/swagger-ui.html
```

### Authentication

1. `POST /api/v1/auth/register` — create a `USER` account (public,
   no token required).
2. `POST /api/v1/auth/login` — exchange email/password for an
   `access_token` + `refresh_token` (public, no token required).
3. Send the access token on subsequent requests:
   ```
   Authorization: Bearer <access_token>
   ```
4. `POST /api/v1/auth/refresh` — exchange a refresh token for a new
   access token once it expires (public, no bearer token required —
   the refresh token itself is the credential).

The very first `SUPER_ADMIN` account is created automatically on
startup from the `SUPER_ADMIN_*` environment variables — you don't
need to register one manually.

### Roles & Access Control

| Role | Description |
|---|---|
| `USER` | Default role on registration. Can browse movies/showtimes, manage own profile, create reservations & payments. |
| `ADMIN` | Can manage theaters, seats, showtimes, and movies (create/update/delete), and view admin reservation/dashboard data. |
| `SUPER_ADMIN` | Everything `ADMIN` can do, plus can create other `ADMIN`/`SUPER_ADMIN` accounts via `POST /api/v1/auth/register-admin`. |

Endpoints without a role note in the spec require only a valid access
token (any authenticated role).

### Endpoint Overview

| Resource | Method & Path | Access |
|---|---|---|
| **Auth** | `POST /api/v1/auth/register` | Public |
| | `POST /api/v1/auth/register-admin` | `SUPER_ADMIN` |
| | `POST /api/v1/auth/login` | Public |
| | `POST /api/v1/auth/refresh` | Public (refresh token) |
| **User** | `PATCH /api/v1/users/me` | Authenticated |
| | `DELETE /api/v1/users/me` | Authenticated |
| | `POST /api/v1/users/me/password` | Authenticated |
| | `PATCH /api/v1/users/me/deactivate` \| `/reactivate` | Authenticated |
| **Movie** | `GET /api/v1/movies` | Authenticated |
| | `GET /api/v1/movies/{id}` | Authenticated |
| | `GET /api/v1/movies/admin` | Authenticated¹ |
| | `POST` \| `PATCH` \| `DELETE /api/v1/movies...` | `ADMIN`/`SUPER_ADMIN` |
| **Theater** | `GET /api/v1/theaters`, `GET /api/v1/theaters/{id}` | Authenticated |
| | `POST` \| `PATCH` \| `DELETE /api/v1/theaters...` | `ADMIN`/`SUPER_ADMIN` |
| **Seat** | `GET /api/v1/theaters/{id}/seats...` | Authenticated |
| | `POST` \| `PATCH` \| `DELETE .../seats...` | `ADMIN`/`SUPER_ADMIN` |
| **Showtime** | `GET /api/v1/showtimes...` (list, by id, by theater/movie, upcoming) | Authenticated |
| | `POST` \| `PATCH` \| `DELETE /api/v1/showtimes...` | `ADMIN`/`SUPER_ADMIN` |
| **Reservation** | `GET` \| `POST /api/v1/reservations` | Authenticated |
| | `GET` \| `DELETE /api/v1/reservations/{id}` | Owner or `ADMIN`/`SUPER_ADMIN` |
| | `GET /api/v1/admin/reservations` | `ADMIN`/`SUPER_ADMIN` |
| **Payment** | `POST /api/v1/payments` | Authenticated |
| | `POST /api/v1/payments/{id}/pay` | Authenticated |
| **Dashboard** | `GET /api/v1/admin/dashboard/summary` | `ADMIN`/`SUPER_ADMIN` |

¹ `GET /api/v1/movies/admin` is currently **not** role-restricted at
the code level despite the `/admin` path — see
[Known Gaps](#known-gaps--roadmap).

For full request/response schemas, query parameters, and per-endpoint
error examples, see [`openapi.yaml`](./openapi.yaml).

### Error Response Format

All errors share a consistent shape:

```json
{
  "code": "FORBIDDEN",
  "message": "Access Denied",
  "status": 403,
  "timestamp": "2026-08-25T17:52:25.0244281"
}
```

Field-level validation errors (e.g. registration form) use an
extended shape with an `errors` map:

```json
{
  "code": "VALIDATION_ERROR",
  "status": 400,
  "timestamp": "2026-08-25T10:15:30",
  "errors": {
    "email": ["must not be blank"],
    "password": ["size must be between 8 and 72"]
  }
}
```

## Reservation Lifecycle

```
User selects seats
        │
        ▼
POST /reservations ──► Redis SETNX lock per seat (15 min TTL)
        │                       │
        ▼                       │
  Reservation: PENDING          │
        │                       │
        ├── User pays in time ──┼──► POST /payments/{id}/pay ──► Reservation: CONFIRMED
        │                       │
        └── 15 min passes ──────┴──► Scheduler (every 60s) marks it EXPIRED,
                                       releases the Redis lock, publishes
                                       SEAT_RELEASED — seat is bookable again
```

## Testing

```bash
./mvnw test
```

> The test suite is currently minimal (context-load smoke test).
> Contributions adding unit/integration coverage for the seat-locking
> and reservation-expiration logic are especially welcome.

## Known Gaps / Roadmap

Tracked from an API-contract review — see
[`openapi.yaml`](./openapi.yaml) for the up-to-date documented
behavior:

- [ ] `GET /api/v1/movies/admin` is not actually role-restricted at
      the code level despite the path — confirm intended behavior.
- [ ] No `GET /api/v1/users/me` to fetch the current user's own
      profile.
- [ ] No logout / refresh-token revocation endpoint.
- [ ] No "forgot password" flow (only authenticated password change,
      which requires knowing the current password).
- [ ] No admin endpoints for listing/managing existing users beyond
      creating new admins.
- [ ] Pagination `size` query params have no upper bound.
