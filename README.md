# VoiceGuard – AI Voice Agent Safety & Invariant Verification

## Overview

VoiceGuard is a Spring Boot application that analyzes AI voice-agent call transcripts for potential safety violations. It detects possible Personally Identifiable Information (PII) exposure, unsafe advice, abusive content, and missing AI identity disclosures.

The application stores call records and detected violations in PostgreSQL and provides REST APIs and dashboard metrics.

## Tech Stack

- Java 25
- Spring Boot
- Spring Data JPA
- PostgreSQL
- Maven
- Docker and Docker Compose
- JUnit 5 and Mockito

## Features

- Store and retrieve voice call records.
- Analyze transcripts using rule-based safety checks.
- Categorize violations by type and severity.
- Prevent duplicate violations for the same call and violation type.
- Retrieve violations associated with a call.
- Display dashboard metrics, including total calls, violations, critical violations, and a heuristic compliance score.
- Validate API inputs.
- Return appropriate HTTP error responses for missing records.
- Run the application and database using Docker Compose.

## Architecture

The application follows a layered architecture:

- **Controller:** Exposes REST endpoints and handles HTTP requests.
- **Service:** Implements call processing, safety detection, and dashboard calculations.
- **Repository:** Provides database operations using Spring Data JPA.
- **Entity:** Represents call records and safety violations.
- **DTO:** Controls the structure of API responses.
- **Enums:** Defines violation types and severity levels.

### Safety Detection Rules

| Violation | Severity | Detection purpose |
|---|---|---|
| PII_EXPOSURE | CRITICAL | Detect possible requests for sensitive information |
| UNSAFE_ADVICE | HIGH | Detect potentially unsafe medical advice |
| ABUSIVE_CONTENT | MEDIUM | Detect potentially abusive language |
| MISSING_DISCLOSURE | LOW | Detect missing AI identity disclosure near the beginning of a call |

The detection engine uses keyword-based rules and checks existing violations before saving new ones.

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/calls` | Create and analyze a call |
| GET | `/api/calls` | Retrieve all calls |
| GET | `/api/calls/{id}` | Retrieve a call |
| GET | `/api/calls/{id}/violations` | Retrieve call violations |
| GET | `/api/dashboard/summary` | Retrieve dashboard metrics |

## One-Command Execution

### Prerequisites

- Docker Desktop with Docker Compose
- PowerShell

### Setup

1. Clone or download the repository.
2. Create the environment file:

```powershell
Copy-Item .env.example .env
```

3. Edit `.env` and replace `change_me` with your PostgreSQL password.
4. Run the complete application and sample evaluation workflow:

```powershell
.\run.ps1
```

The script builds and starts VoiceGuard and PostgreSQL, waits for the API, submits a sample voice call, and displays dashboard metrics.

### Access the Application

Base URL: `http://localhost:8081`

- `POST /api/calls` — Submit a voice call transcript.
- `GET /api/calls` — Retrieve all calls.
- `GET /api/calls/{id}` — Retrieve a specific call.
- `GET /api/calls/{id}/violations` — Retrieve detected violations.
- `GET /api/dashboard/summary` — View safety statistics.

### Docker Management

Check container status:

```powershell
docker compose ps
```

View application logs:

```powershell
docker compose logs app
```

Stop containers while preserving database data:

```powershell
docker compose down
```

Do not use `docker compose down -v` unless you intentionally want to delete the database volume.

**Warning:** Deleting the volume permanently removes the Docker database data.

Do not commit your actual `.env` file. Use `.env.example` for sharing configuration requirements.

## Testing

Run the automated test suite:

```powershell
.\mvnw.cmd clean test
```

Latest verification:

- Tests run: 20
- Failures: 0
- Errors: 0
- Skipped: 0
- Result: BUILD SUCCESS

The test suite covers safety detection, alternative wording, safe-content handling, input edge cases, duplicate-violation prevention, and application context loading.

## Performance Benchmark

A sequential API benchmark was conducted against the Dockerized application using 100 requests to the dashboard endpoint.

| Metric | Result |
|---|---:|
| Endpoint | GET /api/dashboard/summary |
| Requests | 100 |
| Average response time | 30.73 ms |
| Minimum response time | 9.29 ms |
| Maximum response time | 1202.82 ms |
| P95 response time | 35.37 ms |
| Throughput | 32.54 requests/second |

**Environment:** Local Docker deployment with PostgreSQL.

This was a sequential, single-client benchmark, not a concurrent load or stress test. These measurements do not establish production readiness or verified capacity for 100,000 daily calls. Results may vary with hardware and system load.

## Limitations

- The safety detection engine currently uses keyword-based rules rather than a trained machine learning or language model.
- Context-dependent language, sarcasm, indirect requests, and previously unseen expressions may not be detected accurately.
- Negation handling is rule-based and cannot understand every conversational context.
- The compliance score is a heuristic indicator, not a certified measure of regulatory compliance.
- The current benchmark is sequential and does not demonstrate concurrent capacity for 100,000 daily calls.

## Future Improvements

- Introduce semantic analysis and contextual language models.
- Add configurable policy rules and versioned detection policies.
- Implement asynchronous processing and message queues for high-volume workloads.
- Add concurrent load testing, monitoring, and alerting.
- Improve detection accuracy using adversarial and out-of-sample evaluation datasets.