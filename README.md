# Sentinel — Distributed Task Queue

Java 21 · Spring Boot 3 · PostgreSQL · Docker

A concurrency-safe background task queue where multiple workers claim and execute jobs without collisions.

---

## What it solves

When several worker threads pull from the same job table, they can claim the same task twice, or tasks can get silently stuck when a worker crashes mid-execution. Sentinel prevents both.

---

## Key engineering decisions

| Area | Decision | Why |
|------|----------|-----|
| **Concurrency-safe claiming** | PostgreSQL `FOR UPDATE SKIP LOCKED` | Multiple worker threads claim distinct tasks without collisions or duplicate processing |
| **State lifecycle** | `PENDING → PROCESSING → COMPLETED/FAILED` | Strict transitions tracked per task; no orphaned `PROCESSING` states left behind |
| **Self-healing** | Scheduled maintenance job detects stale `PROCESSING` tasks and resets them to `PENDING` | Worker crashes don't permanently stall the queue |
| **Failure recovery** | JUnit 5 integration tests cover worker crash, retry, and retry-exhaustion paths | Failure modes are verified, not assumed |
| **Local development** | Multi-container Docker Compose | One-command stack for PostgreSQL + the queue worker |

---

## Tech stack

**Backend:** Java 21, Spring Boot 3, Spring Data JPA, Hibernate
**Database:** PostgreSQL 16 (row-level locking, `FOR UPDATE SKIP LOCKED`)
**DevOps:** Docker, Docker Compose
**Testing:** JUnit 5, Mockito

---

## Run locally

```bash
git clone https://github.com/Sidharth-Async/task-queue-backend.git
cd task-queue-backend

# Start PostgreSQL and the worker service
docker compose up --build -d

Check worker logs to see tasks being claimed and processed:

docker compose logs -f sentinel

---

Architecture highlights

Task Table
├── id (UUID)
├── payload (JSON)
├── status (PENDING | PROCESSING | COMPLETED | FAILED)
├── claimed_at (timestamp)
├── claimed_by (worker_id)
└── retry_count (int)

1. Worker queries for PENDING tasks with FOR UPDATE SKIP LOCKED
2. Claims row by setting status = PROCESSING, claimed_at = now(), claimed_by = worker_id
3. Executes task payload
4. Marks COMPLETED or FAILED with incremented retry_count
5. Maintenance job resets any task stuck in PROCESSING beyond the timeout window

---
