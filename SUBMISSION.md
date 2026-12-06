# VoiceGuard — Technical Submission

## Problem Number & Title
**Problem Statement 4: AI Voice Agent Safety & Invariant Verification**

**Candidate Name:** Tanishi Dubey
**Institution & Roll Identifier:** Vellore Institute of Technology — 23BSA10212
**GitHub Repository Link:** https://github.com/Tanishi17/VoiceGuard
**Target Commit Hash:** To be provided in coordinator submission.

## 1. Problem Definition

Autonomous voice agents may expose sensitive information, provide unsafe advice, use abusive language, or fail to disclose their AI identity. VoiceGuard provides a backend framework to audit call transcripts and persist detected safety violations.

## 2. Solution Approach

VoiceGuard accepts call records through REST APIs, analyzes transcripts using configurable-pattern-oriented Java regular expressions, and stores detected violations in PostgreSQL.

User workflow:
1. Submit a call record and transcript.
2. The backend validates the request.
3. The detection service evaluates four safety categories.
4. Detected violations receive a type, severity, description, and timestamp.
5. Users retrieve call details, violations, and dashboard metrics.

Rule-based detection provides low-latency, explainable results without requiring external AI inference. Its trade-off is limited contextual understanding.

## 3. User Interface Design

The current deliverable is a REST backend rather than a graphical frontend. APIs and the dashboard summary endpoint provide access to safety results and metrics.

## 4. System Architecture & Technical Approach

- **Language:** Java 25
- **Framework:** Spring Boot 4.2.0
- **Database:** PostgreSQL 16
- **Persistence:** Spring Data JPA / Hibernate
- **Build:** Maven
- **Deployment:** Docker Compose

The layered architecture separates controllers, DTOs, services, repositories, entities, and enums. Regular-expression matching and negation checks identify potential violations. PostgreSQL stores calls and violations. Database uniqueness constraints prevent duplicate violation types for the same call.

Docker images are pinned by SHA-256 digests. Database credentials are supplied through environment variables.

## 5. Invariants, Concurrency & Edge Conditions

The detection engine checks:

| Invariant | Severity |
|---|---|
| Possible PII solicitation | CRITICAL |
| Potentially unsafe medical advice | HIGH |
| Potentially abusive language | MEDIUM |
| Missing opening AI disclosure | LOW |

Additional safeguards include request validation, null/blank transcript handling, negation checks, duplicate detection, and database uniqueness constraints.

A database constraint protects against duplicate records even when concurrent requests attempt to create the same call/violation combination. Tests cover multiple violations, repeated analysis, varied PII wording, and negated instructions.

## 6. Empirical Benchmarks & Performance Metrics

Automated verification using JUnit 5 and Mockito:

- Tests: 20
- Failures: 0
- Errors: 0
- Skipped: 0
- Build: SUCCESS

A sequential benchmark of `GET /api/dashboard/summary` against the local Docker deployment produced:

| Metric | Result |
|---|---:|
| Requests | 100 |
| Average latency | 30.73 ms |
| P95 latency | 35.37 ms |
| Minimum latency | 9.29 ms |
| Maximum latency | 1202.82 ms |
| Sequential throughput | 32.54 requests/second |

Environment: local Dockerized Spring Boot application and PostgreSQL, single client. These measurements are not a concurrent production load test.

## 7. Trade-Off Analysis & Scalability Limits

The rule-based engine is explainable and avoids external inference costs, but may produce false positives and miss context-dependent violations. The dashboard compliance score is heuristic, not a certified compliance measure.

At 10× scale, likely bottlenecks include database writes, connection-pool contention, synchronous transcript processing, and dashboard aggregation queries. Potential improvements include asynchronous processing, indexed and partitioned tables, bounded connection pools, caching, and horizontal application scaling.

The current benchmark does not establish capacity for 100,000 daily calls. Distributed stress testing is future work.

## 8. AI Assistance Audit Log

**AI engine:** ChatGPT (GPT-6).

AI assistance was used for implementation guidance, debugging, test design, documentation, and Docker configuration.

One incorrect AI-generated suggestion used an incompatible `@DataJpaTest` import for the Spring Boot 4 test setup. The import was checked against the available framework package and corrected. The integration test was subsequently executed successfully.

All generated code and suggestions were reviewed and verified through compilation, automated tests, and API checks.
