# ADR-002: Separate JPA entities from the domain model

- Status: Accepted
- Date: 2026-12-17
- Scope: order-service, `adapter/out/persistence`
- Related: ADR-001, ADR-003

## Context

The domain model (`Order`, `OrderItem`, `Money`, `OrderStatus`) protects its invariants through constructors and behaviour: fields are `final` where possible, there are no setters, and the order status only changes through `confirm()` and `cancel()`.

JPA requires classes with a no-arg constructor, mutable fields (or field access), non-final classes for proxies and annotations on classes/fields. Persistence also carries details the domain does not care about: a surrogate key for `order_items` and the `@Version` column used for optimistic locking.

If the domain objects were annotated with JPA:

- the domain would depend on `jakarta.persistence` and Hibernate behaviour;
- the aggregate would need a no-arg constructor and setters, weakening its invariants;
- lazy loading would leak into code outside a transaction (the N+1 exercise is a concrete symptom);
- schema changes and domain rules would be coupled.

## Decision

Keep JPA entities in `adapter/out/persistence`, separate from the domain:

- `OrderJpaEntity` and `OrderItemJpaEntity` represent the tables `orders` and `order_items`.
- `@Version` lives only on `OrderJpaEntity`; optimistic locking is a persistence concern.
- `OrderPersistenceMapper` converts domain ↔ JPA entities explicitly.
- The domain exposes a reconstitution factory (e.g. `Order.reconstitute(...)`) to rebuild an order that already exists in the database (with its id, status and createdAt), separate from the creation constructor, which always creates a new `PENDING` order with a generated id.
- Flyway owns the schema (`V1__create_orders.sql`); Hibernate runs with `spring.jpa.hibernate.ddl-auto=validate` and only validates the mapping.

## Consequences

### Positive

- The domain stays free of Spring/JPA and keeps its invariants regardless of the database.
- Persistence concerns (surrogate id, version column, lazy loading) stay in the adapter.
- Table/schema changes do not force changes to domain rules, only to the mapper.

### Negative

- Duplication: every domain field is declared again in the JPA entity.
- Explicit mapper code to write and keep in sync; a forgotten field is a silent bug unless covered by tests.

### Mitigations

- `ddl-auto=validate` catches mapping/schema drift at startup.
- Persistence tests (`@DataJpaTest` with Testcontainers) round-trip domain → entity → domain.

## Alternatives considered

- **Annotate domain classes with JPA**: less code and fewer classes, but couples the domain to the ORM, forces a no-arg constructor and weakens invariants; rejected because the project's goal is to demonstrate domain isolation.
- **Map with plain SQL/jOOQ**: full control and explicit queries, but gives up automatic dirty checking and adds a different tool to a stack that is practising JPA/Hibernate.

## Notes

- `Order.createdAt` is an `Instant` stored as `timestamptz`; `OrderItem` has no identity in the domain, so `order_items.id` is a database-generated identity column.
