# Order Hub

Study project for an order and payment platform built as microservices, used to practice and demonstrate backend engineering skills (Java / Spring Boot) toward a mid-level position.

> Status: **Phase 1 in progress** — the domain model is implemented; persistence, REST API and integration tests are still to come.

## Stack

- Java 21, Spring Boot 3.x, Maven
- PostgreSQL + Flyway, Redis, RabbitMQ, Kafka (KRaft), MongoDB (audit)
- Docker / docker-compose
- Tests: JUnit 5, Mockito, AssertJ, Testcontainers (real Postgres, never H2), ArchUnit, JaCoCo

## Architecture

`order-service` follows Clean Architecture:

- `domain/` — model (`Order`, `OrderItem`, `OrderStatus`, `Money`) and exceptions; no Spring/JPA dependencies
- `application/` — use cases (`port/in`) and the repository port (`port/out`); orchestration, `@Transactional` here
- `adapter/` — `in/web` (controllers, DTOs, error handling) and `out/persistence` (JPA entities, mappers, repository adapter)
- `config/` — application configuration

The domain does not depend on Spring, JPA or external layers. JPA entities are separate from the domain, and `application` does not depend on `adapter` (enforced by ArchUnit).

## Domain rules

- An `Order` has at least one item; quantity > 0; unit price >= 0.
- `Money` is immutable and `BigDecimal`-based, with scale enforced per currency.
- The total is computed by the domain, never supplied by the client.
- State machine: `PENDING → CONFIRMED | CANCELLED`.

## Implemented so far

- [x] `Money` — immutable value object (`plus`, `minus`, `multipliedBy`, `equals`/`hashCode`)
- [x] `OrderItem` — quantity/price invariants and `subtotal()`
- [x] `Order` — min one item, currency consistency, `total()`, `confirm()`/`cancel()`
- [x] `OrderStatus`
- [ ] Flyway migration, JPA entities and persistence adapter
- [ ] REST API (`POST /api/v1/orders`, `GET /api/v1/orders/{id}`, list, cancel) with RFC 7807 errors
- [ ] N+1 exercise, ArchUnit, Testcontainers

## Running locally

Prerequisites: JDK 21 and Docker.

```bash
docker compose up -d        # PostgreSQL on :5432
./mvnw spring-boot:run      # application (Flyway + JPA)
```

## Tests

```bash
./mvnw test
```
