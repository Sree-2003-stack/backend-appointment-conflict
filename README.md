# Real-Time Appointment Conflict Resolution with Temporal State Replay and Auditability

A synchronous **Spring Boot + Java + MySQL** backend for deterministic appointment scheduling across doctors and rooms.

The system accepts appointment booking events through HTTP, handles **out-of-order events and duplicate events**, resolves overlapping appointments deterministically, maintains versioned appointment state, records an audit trail, and supports reconstructing historical states through replay.

---

## 1. Overview

In a distributed environment, appointment events may arrive:

* Out of chronological order
* More than once
* With overlapping time ranges
* From different sources

This backend ensures that the resulting appointment schedule remains deterministic regardless of event arrival order.

The system:

1. Accepts appointment events through `POST /events`
2. Validates incoming data
3. Stores events in an immutable event log
4. Detects doctor and room conflicts
5. Resolves conflicts deterministically
6. Rebuilds the effective appointment schedule
7. Creates a versioned state snapshot
8. Records an audit decision
9. Supports historical state retrieval through `GET /state/{version}`
10. Handles replayed events idempotently

---

## 2. Key Features

### Event Ingestion

Appointments are submitted synchronously through:

```text
POST /events
```

### Deterministic Conflict Resolution

Events are ordered by:

```text
start_time ASC
event_id ASC
```

The resolver processes events in this deterministic order.

For each event, the appointment is accepted only if it does not overlap with an already accepted appointment that uses the same:

* Doctor, OR
* Room

### Temporal Boundary Handling

Appointments use **half-open intervals**:

```text
[start_time, end_time)
```

Therefore:

```text
09:00 ───── 09:30
             09:30 ───── 10:00
```

is valid.

An appointment ending at `09:30` does not conflict with another appointment starting at `09:30`.

### Idempotency

If an existing `event_id` is submitted again, the stored decision is returned with:

```json
"replay": true
```

The replay does not create another state transition or duplicate event.

### Versioned State

Every unique event ingestion creates a versioned schedule snapshot.

Versions begin at:

```text
1
```

Historical states can be retrieved using:

```text
GET /state/{version}
```

### Auditability

Every decision is recorded with information including:

* Original event payload
* Conflicting events considered
* Resolution strategy
* Decision
* Decision timestamp
* Snapshot version

---

## 3. Technology Stack

| Technology      | Purpose                         |
| --------------- | ------------------------------- |
| Java 17+        | Application language            |
| Spring Boot     | Backend framework               |
| Spring Web      | REST API                        |
| Spring Data JPA | Database persistence            |
| MySQL 8+        | Persistent storage              |
| Maven 3.9+      | Build and dependency management |
| IntelliJ IDEA   | Development environment         |
| Postman         | API testing                     |

No external services, message brokers, microservices, Kafka, Redis, ML, or LLM-based decision-making are required.

---

## 4. Architecture

The application is implemented as a single Spring Boot service.

```text
                    ┌─────────────────────┐
                    │       Postman       │
                    │    / API Client     │
                    └──────────┬──────────┘
                               │
                               │ POST /events
                               ▼
                    ┌─────────────────────┐
                    │     Controller      │
                    │   Event Ingestion   │
                    └──────────┬──────────┘
                               │
                               ▼
                    ┌─────────────────────┐
                    │       Service       │
                    │ Event Processing     │
                    │ Validation           │
                    │ Idempotency          │
                    │ Conflict Resolution  │
                    └──────────┬──────────┘
                               │
                ┌──────────────┼──────────────┐
                ▼              ▼              ▼
        ┌─────────────┐ ┌─────────────┐ ┌─────────────┐
        │ Event Log   │ │   Resolver  │ │ Audit Logic │
        └──────┬──────┘ └──────┬──────┘ └──────┬──────┘
               │               │               │
               └───────────────┼───────────────┘
                               ▼
                       ┌───────────────┐
                       │     MySQL     │
                       │               │
                       │ Event Log     │
                       │ Snapshots     │
                       │ Audit Records │
                       └───────────────┘
                               ▲
                               │
                    GET /state/{version}
```

---

## 5. Conflict Resolution Rules

The system follows deterministic business rules.

### Rule 1 — Event ordering

All events are ordered by:

```text
start_time ASC
event_id ASC
```

Example:

```text
2026-08-20T09:00:00Z / event-b
2026-08-20T09:00:00Z / event-a
```

Since the start times are equal:

```text
event-a < event-b
```

Therefore `event-a` is evaluated first.

### Rule 2 — Overlap detection

Two intervals overlap when:

```text
startA < endB && startB < endA
```

### Rule 3 — Doctor conflict

Two overlapping appointments conflict when they use the same doctor.

### Rule 4 — Room conflict

Two overlapping appointments conflict when they use the same room.

### Rule 5 — Exact boundary

The following is valid:

```text
Appointment A: 09:00 - 09:30
Appointment B: 09:30 - 10:00
```

because:

```text
A.end == B.start
```

### Rule 6 — Deterministic winner

When conflicting events compete, the event appearing earlier in the deterministic ordering wins:

```text
start_time ASC
event_id ASC
```

---

## 6. Data Model

The application maintains three primary persistence structures.

### `appointment_events`

Stores the immutable source events together with their current scheduling decision/projection.

Conceptually:

```text
appointment_events
------------------
event_id
doctor_id
room_id
start_time
end_time
patient_id
source
decision
...
```

### `state_snapshots`

Stores versioned accepted appointment states.

Conceptually:

```text
state_snapshots
--------------
version
snapshot
created_at
```

The snapshot represents the accepted schedule for that version.

### `audit_records`

Stores the decision trace for event processing.

Conceptually:

```text
audit_records
-------------
event
conflicts_considered
resolution_strategy
decision
decision_time
snapshot_version
```

---

# 7. Prerequisites

Install the following:

* Java 17 or later
* Maven 3.9 or later
* MySQL 8 or later
* IntelliJ IDEA
* Postman

Verify Java:

```powershell
java -version
```

Verify Maven:

```powershell
mvn -version
```

Verify MySQL is running before starting the application.

---

# 8. Database Setup

The application uses:

```text
appointment_conflict
```

The default local configuration can create the database automatically.

Default development credentials are:

```text
Username: root
Password: root
```

For a local environment, you can provide explicit environment variables instead.

### Windows PowerShell

```powershell
$env:DB_URL='jdbc:mysql://localhost:3306/appointment_conflict?createDatabaseIfNotExist=true&serverTimezone=UTC'
$env:DB_USER='root'
$env:DB_PASSWORD='your-password'
```

Replace:

```text
your-password
```

with your MySQL password.

---

# 9. Clone the Repository

Clone the public GitHub repository:

```powershell
git clone https://github.com/<your-user>/backend-appointment-conflict.git
```

Navigate into the project:

```powershell
cd backend-appointment-conflict
```

---

# 10. Build the Application

Run:

```powershell
mvn clean install
```

If the build succeeds, start the application with:

```powershell
mvn spring-boot:run
```

The application runs at:

```text
http://localhost:8080
```

---

# 11. API Documentation

## POST `/events`

Creates/processes an appointment booking event.

### Request

```http
POST http://localhost:8080/events
Content-Type: application/json
```

Example:

```json
{
  "event_id": "evt-101",
  "doctor_id": "doctor-7",
  "room_id": "room-2",
  "start_time": "2026-08-20T09:00:00Z",
  "end_time": "2026-08-20T09:30:00Z",
  "patient_id": "patient-8",
  "source": "clinic-portal"
}
```

### Successful event

Expected:

```text
HTTP 200 OK
```

The event is accepted and a new state version is created.

### Conflicting event

Expected:

```text
HTTP 409 Conflict
```

when the event loses a doctor or room conflict according to the deterministic resolver.

### Invalid event

Expected:

```text
HTTP 400 Bad Request
```

for malformed data or invalid appointment intervals.

### Replay

Submitting an existing `event_id` again returns the stored decision and indicates:

```json
{
  "replay": true
}
```

A replay does not create unintended side effects.

---

# 12. GET `/state/{version}`

Returns the versioned accepted appointment state.

Example:

```http
GET http://localhost:8080/state/2
```

If version `2` exists, the corresponding historical snapshot is returned.

If the requested version does not exist:

```text
HTTP 404 Not Found
```

---

# 13. Postman Testing

Create a Postman collection containing:

```text
Appointment Conflict Resolution
│
├── Basic Acceptance
├── Back-to-Back Appointment
├── Doctor Conflict
├── Room Conflict
├── Duplicate Replay
├── Same Start-Time Tie Break
├── Late-Arriving Earlier Event
├── Historical State
├── Invalid Time
└── Missing Required Field
```

### Recommended test sequence

#### 1. Create appointment

```json
{
  "event_id": "post-appointment-101",
  "doctor_id": "doctor-101",
  "room_id": "room-201",
  "start_time": "2026-08-25T14:00:00Z",
  "end_time": "2026-08-25T14:30:00Z",
  "patient_id": "patient-501",
  "source": "postman"
}
```

Expected:

```text
200 OK
```

#### 2. Create overlapping doctor appointment

```json
{
  "event_id": "post-appointment-102",
  "doctor_id": "doctor-101",
  "room_id": "room-202",
  "start_time": "2026-08-25T14:15:00Z",
  "end_time": "2026-08-25T14:45:00Z",
  "patient_id": "patient-502",
  "source": "postman"
}
```

Expected:

```text
409 Conflict
```

because both appointments use `doctor-101` and overlap.

---

# 14. Important Edge Cases

The system should be tested against the following scenarios:

### Same doctor overlap

```text
09:00 - 10:00
09:30 - 10:30
```

Expected: conflict.

### Same room overlap

```text
Doctor A / Room 1 / 09:00 - 10:00
Doctor B / Room 1 / 09:30 - 10:30
```

Expected: conflict.

### Exact boundary

```text
09:00 - 09:30
09:30 - 10:00
```

Expected: both accepted.

### Same start time

```text
event-a / 09:00 - 10:00
event-b / 09:00 - 10:00
```

Expected: lexicographically smaller `event_id` wins.

### Out-of-order event

Submit a later-starting event first, followed by an earlier-starting event.

The effective schedule must be determined by the deterministic event ordering rather than simple arrival order.

### Duplicate event

Submit the same `event_id` multiple times.

Expected:

```text
No duplicate event
No unintended state transition
No unintended side effects
replay = true
```

### Historical replay

Create several versions and query:

```text
GET /state/1
GET /state/2
GET /state/3
...
```

Each version should represent the corresponding historical accepted state.

---

# 15. Automated Tests

Run the complete test suite with:

```powershell
mvn test
```

The automated tests cover important scheduling behavior including:

* Non-overlapping appointments
* Exact temporal boundaries
* Doctor conflicts
* Room conflicts
* Same-start event ID tie breaking
* Out-of-order event processing
* Order-independent replay convergence
* Interacting doctor and room constraints
* Idempotent event replay

---

# 16. Fixtures and Demo Output

Test fixtures are available under:

```text
fixtures/
```

The primary interacting edge-case dataset is:

```text
fixtures/interacting-edge-cases.json
```

The expected decision trace is available under:

```text
demo/
```

Specifically:

```text
demo/expected-decision-trace.md
```

These files provide reproducible scenarios for demonstrating the temporal conflict-resolution behavior.

---

# 17. Project Structure

The repository follows a single Spring Boot application structure.

A typical project organization is:

```text
backend-appointment-conflict/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── ...
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/
│       └── java/
│           └── ...
│
├── fixtures/
│   └── interacting-edge-cases.json
│
├── demo/
│   └── expected-decision-trace.md
│
├── pom.xml
└── README.md
```

---

# 18. Event Processing Flow

A submitted event follows this general flow:

```text
POST /events
      │
      ▼
Validate Request
      │
      ▼
Check event_id
      │
      ├── Existing → Return stored decision
      │
      ▼
Persist Source Event
      │
      ▼
Load Event History
      │
      ▼
Deterministic Ordering
(start_time, event_id)
      │
      ▼
Conflict Resolution
      │
      ▼
Build Effective Schedule
      │
      ▼
Create Versioned Snapshot
      │
      ▼
Create Audit Record
      │
      ▼
Return Decision
```

---

# 19. Replay and Determinism

The central design principle is that **arrival order is not the business ordering**.

For example, events may arrive as:

```text
09:30 event
09:00 event
09:15 event
```

The resolver evaluates them using:

```text
09:00 event
09:15 event
09:30 event
```

with `event_id` used as the secondary ordering key when start times are equal.

This allows the system to converge on the same effective schedule when the same event history is replayed.

---

# 20. Auditability

Each event-processing decision should be explainable through the audit information.

For example:

```text
Event:
    event-003

Decision:
    REJECTED

Strategy:
    DETERMINISTIC_TEMPORAL_RESOLUTION

Conflict:
    Existing appointment event-001

Resource:
    doctor-7

Reason:
    Time interval overlaps with an already accepted
    appointment for the same doctor.

Snapshot Version:
    3
```

This makes the decision trace useful for debugging, demonstrations, and historical analysis.

---

# 21. Non-Functional Requirements

### Determinism

Identical event histories and configuration should produce the same logical accepted schedule.

### Idempotency

Reprocessing an existing event must not create unintended side effects.

### Auditability

Every decision must be explainable using persisted audit information.

### Replayability

Historical events must be usable to reconstruct historical appointment states.

### Consistency

The effective schedule must never contain overlapping accepted appointments for the same doctor or room.

### Performance

The MVP processes events synchronously within a single Spring Boot application without requiring distributed infrastructure.

---

# 22. Constraints

This project intentionally uses a minimal architecture.

### Included

* Java
* Spring Boot
* MySQL
* Maven
* Postman
* IntelliJ IDEA

### Not Included

* Kafka
* Redis
* Microservices
* Distributed message brokers
* External APIs
* Machine Learning
* LLM-based decision making
* Frontend application

---

# 23. Submission Checklist

Before submitting the project, verify:

* [ ] Repository is public on GitHub
* [ ] Application starts successfully
* [ ] MySQL connection works
* [ ] `mvn clean install` succeeds
* [ ] `mvn test` succeeds
* [ ] `POST /events` works
* [ ] `GET /state/{version}` works
* [ ] Doctor conflicts are handled
* [ ] Room conflicts are handled
* [ ] Exact boundaries are accepted
* [ ] Same-start events use `event_id` tie breaking
* [ ] Out-of-order events are handled
* [ ] Duplicate events are idempotent
* [ ] Historical versions remain available
* [ ] Audit records are generated
* [ ] Fixtures are included
* [ ] Expected decision trace is included
* [ ] README contains setup instructions
* [ ] Postman tests have been executed
* [ ] No prohibited technologies are required

---

# 24. Running the Complete Project

From the project root:

```powershell
mvn clean install
```

Then:

```powershell
mvn spring-boot:run
```

The backend will be available at:

```text
http://localhost:8080
```

Run automated tests:

```powershell
mvn test
```

Use Postman to manually exercise:

```text
POST /events
GET /state/{version}
```

---

## 25. Project Goal

The goal of this project is not simply to create an appointment CRUD API.

It demonstrates how a backend can maintain a **deterministic temporal state** when events can arrive out of order, be duplicated, or conflict with existing appointments.

The key capabilities demonstrated are:

```text
Event Ingestion
       ↓
Idempotency
       ↓
Temporal Ordering
       ↓
Conflict Resolution
       ↓
Versioned State
       ↓
Audit Trail
       ↓
Historical Replay
```

This makes the project suitable for demonstrating backend concepts involving **event processing, deterministic state reconstruction, temporal conflict resolution, auditability, and replayability**.
