# Phase 1: what needs to be done (2 to 3 weeks)

Following the plan as is, with `port/in` and `port/out`.

## 0. Initial setup (1 day)

- [X] Create the `order-hub/` repository with the folders `services/`, `infra/`, `docs/adr/`
- [X] Generate `order-service` (Spring Initializr): Java 21, Spring Boot 3.x, Maven
- [X] Dependencies:
    - Web, Validation, Data JPA, Actuator
    - PostgreSQL driver, Flyway (`flyway-core` and `flyway-database-postgresql`)
    - `springdoc-openapi-starter-webmvc-ui`
    - Tests: `spring-boot-starter-test`, Testcontainers (`junit-jupiter`, `postgresql`), `spring-boot-testcontainers`, ArchUnit
    - JaCoCo plugin
- [X] `infra/docker-compose.yml` with Postgres (named volume and healthcheck)
- [X] Create the full package structure (the tree we already have), empty
- [X] Initial README and ADR-001: "Why Clean Architecture"

## Week 1: Domain and use cases (no Spring in the domain)

**Domain (`domain/`)**
- [X] `Money` (BigDecimal + currency, immutable, with addition and multiplication)
- [X] `OrderStatus`: `PENDING`, `CONFIRMED`, `CANCELLED`
- [X] `OrderItem` (product, quantity > 0, unit price >= 0)
- [X] `Order`: at least 1 item, total calculated by the domain itself, `confirm()` and `cancel()` methods with the state machine (`PENDING → CONFIRMED | CANCELLED`)
- [ ] Exceptions: `InvalidOrderStateException`, `OrderNotFoundException`

**Application (`application/`)**
- [ ] `port/out/OrderRepository` (interface: `save`, `findById`, paginated search with filters)
- [ ] `port/in/`: `CreateOrderUseCase`, `GetOrderUseCase`, `ListOrdersUseCase`, `CancelOrderUseCase`
- [ ] `service/`: the four implementations, with `@Transactional` here and not in the controller

**Tests**
- [X] Domain unit tests (creation, total, valid and invalid transitions)
- [ ] Service unit tests with Mockito on `OrderRepository`
- [X] **ArchUnit:** test that fails if `domain` depends on `application`, `adapter` or Spring, and if `application` depends on `adapter`

## Week 2: Persistence and REST

**Database**
- [X] Flyway `V1__create_orders.sql`: tables `orders` and `order_items`, with the `idempotency_key` (unique) and `version` columns
- [X] Indexes on `customer_id`, `status`, `created_at` (justify each one in the ADR)
- [ ] `OrderJpaEntity` and `OrderItemJpaEntity` separate from the domain, with `@Version` on `orders`
- [ ] `OrderPersistenceMapper` and `OrderPersistenceAdapter` (implements `OrderRepository`)
- [X] ADR-002: JPA entities separate from the domain (extra cost versus isolation)

**N+1 exercise**
- [ ] Enable `hibernate.generate_statistics` and SQL logging
- [ ] Reproduce the N+1 on the order listing with items
- [ ] Fix with `@EntityGraph`/`join fetch`
- [ ] Handle the `join fetch` + pagination issue (`@BatchSize` or two-step query)
- [ ] Record the query count before and after in the README

**API (`adapter/in/web`)**
- [ ] `POST /api/v1/orders`, with the `Idempotency-Key` header (same key returns the same order, 200 instead of 201)
- [ ] `GET /api/v1/orders/{id}`
- [ ] `GET /api/v1/orders` with `status`, `customerId`, `page`, `size`, `sort`
- [ ] `POST /api/v1/orders/{id}/cancel` (409 if the transition is invalid)
- [ ] Request and response DTOs with Bean Validation, and mapper
- [ ] `GlobalExceptionHandler` with `ProblemDetail` (RFC 7807)
- [ ] springdoc/Swagger UI with examples

## Week 3: Integration tests and polish

- [ ] Testcontainers with real Postgres (do not use H2)
- [ ] `@DataJpaTest` for the persistence adapter
- [ ] `@WebMvcTest` for the controller (status codes and error bodies)
- [ ] `@SpringBootTest` for the full flow: create, get, list, cancel
- [ ] Idempotency test (two calls with the same key)
- [ ] Optimistic locking concurrency test (two simultaneous cancellations)
- [ ] JaCoCo configured (~80% target in domain and application)
- [ ] Actuator (`/actuator/health`) and `dev` and `test` profiles
- [ ] Final README: how to run, endpoints, layer diagram

## Done when

- [ ] `mvn verify` passes from scratch, with Docker running
- [ ] Swagger UI shows and executes all endpoints
- [ ] ArchUnit protects the layers
- [ ] The N+1 is documented with before and after
- [ ] There are at least 2 ADRs and a README another person could follow

## Suggested work order

Domain → domain tests → ArchUnit → use cases → migration and persistence → controller → N+1 → integration tests → README. This way each step is testable before the next one starts.
