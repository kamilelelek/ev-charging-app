# EV Charging

A web app for electric car drivers in Great Britain. It shows how green the UK energy mix is over the next days, finds the cleanest time to charge and lets you book a charger.

**Live app:** https://ev-charging-app-frontend-bz95.onrender.com
**API:** https://ev-charging-app-9wpi.onrender.com/api/chargers

> Both services run on Render's free plan. 
## Features

| Area | What it does |
| --- | --- |
| Energy mix | Average share of every generation source for 3 days ahead, the share of clean energy (biomass, nuclear, hydro, wind, solar) and the cleanest day highlighted |
| Charging window | For 1–6 hours of charging, finds the cleanest window in the next two days, also across midnight, with its start, end and share of clean energy |
| Reservations | Book a specific charger for a chosen time, see availability in a weekly calendar, list and cancel your own reservations |

## Tech stack

| Part | Technology |
| --- | --- |
| Backend | Java 21, Spring Boot 4.2, Spring Data JPA, Flyway, RestClient |
| Database | PostgreSQL 17 (Neon in production, Docker locally) |
| Frontend | React 19, TypeScript, Vite, React Router, Recharts, FullCalendar, Luxon |
| Tests | JUnit 5, Mockito, AssertJ, Testcontainers, MockMvc, Vitest, Testing Library |
| Deployment | Render (backend as a Docker web service, frontend as a static site), Neon |

## Repository structure

```
backend/    Spring Boot API
  src/main/java/org/example/evbackend/
    client/       Carbon Intensity API client
    config/       clock, CORS
    controller/   thin REST controllers, one package per feature
    dto/          request and response records
    exception/    domain exceptions and the global handler (ProblemDetail)
    mapper/       entity -> DTO mappers
    model/        JPA entities and enums
    repository/   Spring Data repositories
    service/      business logic
  src/main/resources/db/migration/   Flyway migrations
frontend/   React app
  src/
    api/          typed API client, one module per resource
    hooks/        data fetching and state
    components/   UI components
    pages/        one page per tab
    utils/        time zone, energy, calendar export and error helpers
```

Every layer of the backend is split by feature (`charger`, `energymix`, `reservation`) and the tests mirror the same packages.

## Running locally

Requirements: JDK 21+, Node.js 22+, Docker.

**Backend** (port 8085, starts PostgreSQL from `compose.yaml` on port 5433 by itself):

```bash
cd backend
./mvnw spring-boot:run
```

**Frontend** (port 5173):

```bash
cd frontend
cp .env.example .env.local
npm ci
npm run dev
```

**Tests:**

```bash
cd backend
./mvnw clean test
```

```bash
cd frontend
npm test
```

Backend tests need Docker, because the integration test starts its own PostgreSQL with Testcontainers.

### Configuration

| Variable | Where | Purpose |
| --- | --- | --- |
| `SPRING_PROFILES_ACTIVE=prod` | backend | production profile, Docker Compose disabled |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | backend | JDBC connection, e.g. `jdbc:postgresql://<host>/<db>?sslmode=require` |
| `FRONTEND_URL` | backend | allowed CORS origin |
| `PORT` | backend | HTTP port, set by the platform |
| `VITE_API_URL` | frontend | backend address, set at build time |

Other settings (Carbon Intensity URL, client timeouts, time zone, booking horizon) live in `application.properties`.

## API

All times are ISO-8601 instants in UTC. Errors are returned as `application/problem+json` (`ProblemDetail`).

| Method and path | Description |
| --- | --- |
| `GET /api/energy-mix` | mix for today, tomorrow and the day after (UK days) |
| `GET /api/charging-window?hours=1..6` | cleanest window in the next two days |
| `GET /api/chargers` | list of chargers |
| `POST /api/reservations` | create a reservation, body `{chargerId, start, hours}`, header `X-Client-Token` |
| `GET /api/reservations?chargerId&from&to` | active reservations of a charger for the calendar, range up to 31 days |
| `GET /api/reservations/mine` | reservations of the client from `X-Client-Token` |
| `POST /api/reservations/{id}/cancel` | cancel own reservation |

| Status | When |
| --- | --- |
| 400 | invalid input, start not on a full hour, in the past or more than 7 days ahead, missing client token |
| 404 | unknown charger or reservation (also someone else's reservation) |
| 409 | slot already taken, private charger, reservation already cancelled or started |
| 502 / 503 | Carbon Intensity API failed / not enough forecast data |

## Design decisions

| Area | Decision | Why |
| --- | --- | --- |
| Time | UK days are computed in `Europe/London`, the API returns UTC instants, the current time comes from an injected `Clock` | days in the energy mix must follow the UK calendar, not UTC; a fixed clock keeps time-based tests stable |
| Energy mix | The third day may be partial | the forecast covers about 48 hours; the UI says so instead of hiding the day |
| Charging window | Only future intervals; windows with gaps in the data are skipped; 503 when no full window exists | a window cannot start in the past and incomplete data must not produce a wrong answer |
| Reservations | Start on a full hour, 1–6 hours, at most 7 UK calendar days ahead; cancelling changes the status | rules from the task plus a booking horizon; history stays in the database and a cancelled slot becomes free again |
| Overlaps | Checked in the service, with a pessimistic lock on the charger row, and guarded by a PostgreSQL `EXCLUDE` constraint | the service gives a clear 409, the lock removes the race between two requests, the constraint is the last line of defence |
| Identity | Anonymous client token (UUID in `localStorage`, sent as `X-Client-Token`) | the task needs "my reservations" without accounts; someone else's reservation answers 404 so its existence is not revealed |
| Calendar endpoint | Shows only that a slot is taken, never whose it is; range limited to 31 days | availability is public, ownership is not; the limit prevents huge queries |
| Charger model | One charger is one bookable unit with a single id and a single connector | real charging stations usually have two or more connectors, each with its own id and its own bookings; the task asks for reserving a specific charger, so one level is enough here (see known limitations) |
| Private charger | Listed, but cannot be booked (409) | shows a business rule and how the UI handles it |
| Errors | One global handler, `ProblemDetail` everywhere | one error format for the frontend |
| Configuration | URLs, timeouts, CORS origins and limits come from properties or environment variables | nothing environment-specific is hard-coded |
| Frontend data | Fetching and state live in hooks, components only render | components stay simple and easy to test |
| Frontend errors | Known API errors are mapped to plain messages (for example "This charger is already booked at the selected time") | raw backend messages contain UTC timestamps and ids |
| Frontend types | API types are written by hand in `src/api/types.ts` | the API is small and stable; generating them from OpenAPI would be the next step if it grows |

## Testing strategy

A test is kept only if it protects a rule from the task or one of the decisions above.

**Backend (48 tests)**

| Test | Risk it covers |
| --- | --- |
| `CarbonIntensityClientTest` | wrong URL format for dates, broken parsing, API errors not mapped |
| `EnergyMixCalculatorTest` | wrong averages, missing fuel not counted as 0, clean share including non-clean sources |
| `EnergyMixServiceTest` | UK day boundaries in summer and winter, grouping by UK date, cleanest window, skipping started intervals and gaps, too little data |
| `EnergyMixControllerTest`, `ChargingWindowControllerTest` | invalid `hours` returning 500 instead of 400, error format, CORS |
| `ReservationTest` | cancelling twice or after the start |
| `ReservationServiceTest` | end time, full hours, start in the past, booking horizon in UK time, overlap without saving, calendar range |
| `ReservationIntegrationTest` (real PostgreSQL) | overlaps and adjacent slots, freeing a slot, private charger, validation, own reservations only, two concurrent bookings, the database constraint |

Tests run with `-Duser.timezone=America/Toronto` so code that depends on the server time zone fails.

**Frontend (40 tests)**

| Test | Risk it covers |
| --- | --- |
| `client.test.ts` | API errors and network failures not turned into readable messages |
| `reservations.test.ts` | client token not sent, or different between requests |
| `time.test.ts` | wrong UK ↔ UTC conversion around summer time and midnight, wrong booking horizon |
| `reservationErrors.test.ts` | raw backend messages shown to the user |
| `energy.test.ts` | wrong cleanest day |
| `ics.test.ts` | broken calendar file or unescaped text |
| `MyReservations.test.tsx` | cancel or export offered for past or cancelled reservations |
| `ReservationForm.test.tsx` | page reload on submit, double submit, dates outside the allowed range |
| `ChargerPicker.test.tsx` | private charger selectable |
| `ChargingWindowPage.test.tsx` | result not in UK time, missing error message |

Frontend tests also run in the `America/Toronto` time zone.

## Extras

- Weekly availability calendar; clicking a free hour fills in the form, your own bookings are marked
- Export of a reservation to Google, Apple or Outlook calendar (`.ics`)
- Bookings limited to 7 days ahead, in the API and in the UI
- Private charger visible but not bookable
- Responsive layout
- Clean and non-clean sources shown as two colour families in the chart
- Clear error messages and retry buttons when data cannot be loaded

## Known limitations and next steps

- No user accounts: reservations are tied to one browser. Accounts would replace the client token.
- A charger has one connector. In a real app a charging station would be split into connectors (for example two cables), each with its own id, type, power and reservations, so two cars could charge at the same station at the same time.
- The free hosting plan sleeps, so the first request after a break is slow.
- Times are shown in UK time only.
- Possible next steps: e-mail confirmation of a booking, OpenAPI documentation with generated frontend types, Polish language version.
