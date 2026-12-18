# ADR-001: Why Clean Architecture

- Status: Accepted
- Date: 2026-12-17
- Scope: order-service

## Context

Order Hub is a study/portfolio project for practising backend engineering with Java and Spring Boot.

The order domain carries real business rules: an order must have at least one item, money is handled with `BigDecimal` and a currency, the order follows a state machine (`PENDING → CONFIRMED | CANCELLED`), the total is derived from the items and creation is idempotent. The same domain will later be driven by a web API, a database and, in Phase 3, messaging (RabbitMQ/Kafka).

If business rules live inside controllers or services that depend directly on Spring, JPA or messaging, they become hard to test without infrastructure and expensive to change when a framework or storage detail changes. The project is also meant to demonstrate separation of concerns and explicit dependency direction.

## Decision

Adopt Clean Architecture in `order-service` with four top-level packages:

- `domain`: model (`Order`, `OrderItem`, `OrderStatus`, `Money`) and domain exceptions. No Spring, JPA or other framework dependencies.
- `application`: use case interfaces (`application/port/in`), outbound port interfaces (`application/port/out`) and use case implementations (`application/service`). `@Transactional` lives here.
- `adapter`: inbound adapters (`adapter/in/web`) and outbound adapters (`adapter/out/persistence`) that translate between the outside world and the application/domain.
- `config`: framework configuration.

Dependencies point inward: `adapter → application → domain`. `domain` depends on nothing; `application` does not depend on `adapter`. JPA entities are separate from the domain (see ADR-002).

The rules are enforced by ArchUnit tests (`ArchitectureTest`), not only by convention.

## Consequences

### Positive

- Business rules can be unit-tested without a Spring context, database or web layer (fast tests).
- Storage, web and messaging details can change without touching the domain.
- Dependencies are explicit in imports; architecture drift is caught by the ArchUnit test in the build.

### Negative

- More types and indirection: ports, services, DTOs and mappers for what could be a single class in a layered CRUD.
- Mapping cost between domain objects and JPA entities (see ADR-002).
- Overkill for simple CRUD; the benefit appears when rules grow and when there is more than one entry point.

## Alternatives considered

- **Classic layered architecture** (controller → service → repository): fewer classes and familiar to most teams, but business rules end up mixed with Spring/JPA and are harder to test in isolation.
- **Package by feature**: good for large teams, but does not by itself solve framework coupling; can be combined with this structure later.
- **Hexagonal architecture / Ports & Adapters**: essentially the same dependency rule with different names; the chosen naming (`port/in`, `port/out`, `adapter`) already reflects it.

## Notes

- `@Transactional` on services is an application-level transaction boundary and is allowed in `application`; only `domain` must stay framework-free.
