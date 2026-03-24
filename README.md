# Distributed Task Queue

A high-performance backend system for managing asynchronous job processing.

## 🛠 Tech Stack
- **Language:** Java 25
- **Framework:** Spring Boot 4.x
- **Database:** PostgreSQL (Dockerized)
- **Architecture:** Layered (Controller -> Service -> Repository)

## 🚀 Key Features
- **UUID Primary Keys:** Secure, non-sequential task identification.
- **State Management:** Strict transitions from `PENDING` -> `PROCESSING` -> `COMPLETED`.
- **Dockerized Environment:** One-command database setup.

## 🚦 How to Run
1. `docker-compose up -d`
2. `./mvnw spring-boot:run`
