# Scooter Fleet Tracking System

A RESTful backend application that receives continuous telemetry data from electric scooters,
detects operational events in real time (low battery, overspeed, region entry), and exposes
statistics and query endpoints over that data.

Built for the Backend Internship Case (Memduha Taşdelen) using **Java 25** and **Spring Boot 4.1.0**.

---

## Tech Stack

- **Language:** Java 25
- **Framework:** Spring Boot 4.1.0 (Spring Web, Spring Validation, Spring Data JPA)
- **Build tool:** Maven (via Maven Wrapper, `mvnw`)
- **Persistence:** H2 (in-memory)
- **Object mapping:** Lombok (entities), Jackson (region JSON loading)
- **Testing:** JUnit 5, Mockito

---

## How to Build

From the project root:

```bash
# Windows
.\mvnw.cmd clean compile

# macOS / Linux
./mvnw clean compile
```

No local Maven installation is required — the Maven Wrapper downloads everything needed on first run.

## How to Run

```bash
# Windows
.\mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

The application starts on **`http://localhost:8080`**.

On startup, `RegionLoader` reads `src/main/resources/regions.json` and loads the three
predefined operational regions (Kadıköy Charging Station, Beşiktaş No Parking Zone,
Şişli Maintenance Center) into memory.

## How to Run with Docker

Alternatively, run the application in a container (no local Java/Maven installation required):

```bash
docker compose up
```

This builds the image (multi-stage build: Maven compiles the project, then the jar
runs on a lightweight JRE base image) and starts the application on `http://localhost:8080`,
identical to running it locally.

To build and run without Compose:

```bash
docker build -t scooter-fleet-tracking .
docker run -p 8080:8080 scooter-fleet-tracking
```

### H2 Console

The database console is available at `http://localhost:8080/h2-console` while the app is running.

- **JDBC URL:** `jdbc:h2:mem:scooterdb`
- **User Name:** `sa`
- **Password:** *(leave empty)*

## How to Run Tests

```bash
# Windows
.\mvnw.cmd test

# macOS / Linux
./mvnw test
```

---

## API Documentation (Swagger / OpenAPI)

While the application is running, interactive API documentation is available at:

```text
http://localhost:8080/swagger-ui.html
```

Every endpoint below can be explored and tried directly from that page.

---

## API Endpoints & Sample Requests

Base path: `/api/v1`

### 1. Send Telemetry

```text
POST /api/v1/telemetry
Content-Type: application/json

{
  "scooterId": "SC-1023",
  "timestamp": "2026-07-12T10:15:34Z",
  "latitude": 41.01245,
  "longitude": 29.08392,
  "batteryLevel": 67,
  "speed": 18.4
}
```

Processes the telemetry: updates the scooter's known state, accumulates travelled distance,
and evaluates region-entry, low-battery, and overspeed rules.

### 2. Get Scooter Status

```text
GET /api/v1/scooters/{id}
```

Example: `GET /api/v1/scooters/SC-1023`

```json
{
  "id": "SC-1023",
  "battery": 62,
  "speed": 17,
  "latitude": 41.12,
  "longitude": 29.05,
  "lastUpdate": "2026-07-12T10:20:00Z"
}
```

### 3. Get Total Distance Travelled

```text
GET /api/v1/scooters/{id}/distance
```

```json
{
  "scooterId": "SC-1023",
  "distanceKm": 42.37
}
```

### 4. List Events

```text
GET /api/v1/events
GET /api/v1/events?type=LOW_BATTERY
GET /api/v1/events?scooterId=SC-1023
GET /api/v1/events?type=OVERSPEED&scooterId=SC-1023
GET /api/v1/events?page=0&size=20
```

```json
[
  {
    "scooterId": "SC-1023",
    "type": "REGION_ENTRY",
    "description": "SC-1023 has entered the region: Kadıköy Charging Station",
    "timestamp": "2026-07-12T10:15:34Z"
  }
]
```

### 5. Get Statistics

```text
GET /api/v1/statistics
```

```json
{
  "activeScooters": 842,
  "lowBatteryScooters": 37,
  "overspeedEvents": 124,
  "regionEntries": 5267,
  "totalDistanceKm": 18234.5
}
```

A ready-to-use `test-requests.http` file (REST Client format) is included in the project root
with working examples for all endpoints above.

---

## Architecture

The project follows a **layered architecture** with clear separation of responsibilities:

```text
com.internship.scooterfleet
├── controller/     REST endpoints — parse requests, delegate to services, return responses
├── service/        Business logic
│   └── detection/  Strategy Pattern implementations (see below)
├── event/          Observer Pattern implementation (see below)
├── entity/         JPA entities (Scooter, Event, EventType)
├── model/          Non-persisted domain models loaded from JSON (Region, RegionType)
├── dto/            Request/response data carriers (Java records)
├── repository/     Spring Data JPA repositories
├── exception/      Custom exceptions + centralized exception handling
└── config/         Application startup configuration (region loading)
```

Controllers never talk to repositories directly — every request flows through a service layer,
keeping each layer responsible for exactly one concern (routing vs. business logic vs. persistence).

---

## Design Decisions

- **Scooter identity is split into two fields.** `Scooter.id` is an auto-generated `Long`
  (internal database key), while `Scooter.scooterId` is the human-readable, unique `String`
  identifier (`"SC-1023"`) that telemetry payloads and API paths use. This keeps the database's
  internal bookkeeping separate from the domain identifier scooters actually report.
- **Regions are not persisted.** They are static reference data defined in `regions.json` and
  loaded into memory once at startup (`RegionLoader`, a `CommandLineRunner`). There is no
  requirement to create/update/delete regions at runtime, so a database table would add
  unnecessary complexity.
- **Total distance is accumulated incrementally.** Each `Scooter` entity carries a
  `totalDistanceKm` field. On every telemetry update, the Haversine distance between the
  scooter's previous known position and the new position is computed and added to this running
  total, before the position is overwritten. The very first telemetry for a scooter is skipped
  (no previous position exists yet).
- **DTOs are Java `record`s**, kept strictly separate from JPA entities, so that internal
  persistence details never leak into the API surface and entity changes don't silently break
  API contracts.
- **All custom exceptions extend `RuntimeException`** (unchecked) rather than the checked
  `Exception`, keeping the call chain free of `throws` clauses and avoiding friction inside
  lambda expressions used throughout the Stream-based filtering logic.

### Design Pattern 1 — Strategy (`service/detection`)

The three detection rules (region entry, low battery, overspeed) are each implemented as a
separate class conforming to a shared `RuleDetector` interface:

```java
public interface RuleDetector {
    Optional<Event> detect(TelemetryRequest request, Scooter scooter);
}
```

`LowBatteryDetector`, `OverspeedDetector`, and `RegionEntryDetector` each encapsulate their own
detection logic *and* their own deduplication state (a `Map` tracking either a boolean flag or a
last-triggered timestamp per scooter). None of them persist anything — they return an
`Optional<Event>` and let the caller decide what to do with it.

**Why:** Before this refactor, all three rules lived as sequential `if` blocks inside one large
`TelemetryService.processTelemetry()` method. This made the method hard to read, hard to test in
isolation, and guaranteed to keep growing every time a new rule was added. With the Strategy
Pattern, each rule is independently testable (see the `service/detection` test package), and
adding a fourth rule in the future requires only a new class — `TelemetryService` doesn't change
at all.

### Design Pattern 2 — Observer (`event` package)

When a detector produces an `Event`, `TelemetryService` no longer persists or logs it directly.
Instead, it publishes an `EventNotification` via Spring's `ApplicationEventPublisher`:

```java
eventPublisher.publishEvent(new EventNotification(event));
```

Two independent `@EventListener` components react to this notification, unaware of each other:

- `EventPersistenceListener` — saves the event to the database
- `EventLoggingListener` — writes a structured log line via SLF4J

**Why:** This keeps `TelemetryService` focused purely on orchestration (update scooter state,
ask each detector, publish what happened) rather than knowing *every* downstream consequence of
an event. Adding a new consequence (e.g. a future notification service) requires only a new
`@Component` with an `@EventListener` method — no existing code needs to change.

---

## Assumptions

- **"Active scooters"** (in `/statistics`) is interpreted as the total count of scooters known
  to the system (i.e. every scooter that has sent at least one telemetry payload), since the
  case description does not define a separate "inactive" state.
- **Region matching** assumes a scooter can be within 100m of at most one region at a time in
  practice, since the three example regions are geographically far apart. The `RegionEntryDetector`
  therefore returns on the first matching region rather than checking for multiple simultaneous
  matches — this keeps `RuleDetector`'s contract consistent (`Optional<Event>`, not `List<Event>`)
  across all three detectors.
- **Region deduplication window** (2 minutes) and **overspeed deduplication window** (30 seconds)
  are tracked per `scooterId` (+ region name, for region entries) using in-memory maps. This state
  resets on application restart, which is acceptable for the scope of this case (H2 is in-memory
  as well, so all data resets together).
- **Filtering on `GET /events`** with both `?type=` and `?scooterId=` applies both filters
  together (logical AND), matching only events that satisfy both conditions.
- **Pagination on `GET /events`** (`?page=`, `?size=`, defaulting to page 0 / size 20) is applied
  in-memory after filtering, rather than at the database query level. This keeps the filtering
  logic (which combines two independent, optional conditions) simple, and is an acceptable
  trade-off at this project's scale.

---

## Testing

Unit tests cover all critical business logic:

- **`DistanceCalculatorTest`** — verifies the Haversine formula produces the expected distance
  between two known coordinates, and that identical coordinates yield zero distance.
- **`LowBatteryDetectorTest`** — verifies that an event is produced when battery is below 15%,
  and that no event is produced above that threshold.
- **`OverspeedDetectorTest`** — verifies that an event is produced when speed exceeds 35 km/h,
  and that no event is produced at or below that threshold.
- **`RegionEntryDetectorTest`** — uses Mockito to mock `RegionLoader` (avoiding the need to load
  the real `regions.json` at startup), verifying that an event is produced when a scooter is
  within 100m of a known region, and that no event is produced when it is far from every region.

Because each detection rule lives in its own class (Strategy Pattern), each one can be tested in
complete isolation without needing to spin up the full `TelemetryService` or a database — a
direct, practical benefit of the chosen design.

---

## Bonus Features Implemented

- **OpenAPI / Swagger** — interactive API docs at `/swagger-ui.html` (see above)
- **Pagination** — `GET /api/v1/events` supports `?page=` and `?size=` query parameters
- **Structured Logging** — `EventLoggingListener` logs in a consistent `key=value` format
  (`event_type=... scooter_id=... description=...`) rather than free-text, making log lines
  easier to parse and filter
- **Docker / Docker Compose** — see "How to Run with Docker" above
- **Global Exception Handling** — centralized via `GlobalExceptionHandler` (`@RestControllerAdvice`)
- **API Versioning** — all endpoints are namespaced under `/api/v1`

---

## Project Status

All 8 mandatory functional requirements, both required design patterns, logging, validation,
centralized exception handling, and unit tests for all critical business logic are implemented
and verified — both manually (via `test-requests.http` and the H2 console) and automatically
(via the test suite). Several bonus features (Swagger, Pagination, Structured Logging, Docker)
have also been added; see commit history for details.
