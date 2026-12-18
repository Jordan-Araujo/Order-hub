# ADR-003: Orders schema and indexes (V1)

- Status: Accepted
- Date: 2026-12-17
- Scope: order-service, database schema
- Related: ADR-002

## Context

`order-service` must persist orders and their items. The Phase 1 API will support: create an order with an `Idempotency-Key` header, get by id, list with filters (`status`, `customerId`) and pagination/sorting, and cancel with optimistic locking.

Domain rules that shape the schema: `Money` uses `BigDecimal` and a currency; an order has at least one item and a single currency; status is `PENDING → CONFIRMED | CANCELLED`; the total is derived from the items; the same idempotency key must never create two orders.

PostgreSQL 17 is the database. Flyway owns the schema and Hibernate validates the mapping (`ddl-auto=validate`).

## Decision

Migration `V1__create_orders.sql` creates `orders` and `order_items`.

### `orders`

- `id UUID PRIMARY KEY` — generated in the domain (`UUID.randomUUID()`), so the id is known before the insert.
- `customer_id UUID NOT NULL`
- `status VARCHAR(20) NOT NULL`, `CONSTRAINT ck_orders_status CHECK (status IN ('PENDING', 'CONFIRMED', 'CANCELLED'))` — varchar + check instead of a native Postgres enum, which is awkward to alter and not portable.
- `currency VARCHAR(3) NOT NULL` — ISO code of the order currency (denormalized from the items). `varchar` instead of `char`: Hibernate maps `String` to `varchar` and `ddl-auto=validate` rejects the `char`/`varchar` mismatch; PostgreSQL `char(n)` also blank-pads values and is discouraged in favor of `varchar`/`text`.
- `idempotency_key VARCHAR(255) NOT NULL`, `CONSTRAINT uk_orders_idempotency_key UNIQUE` — the unique constraint is the guarantee against concurrent duplicate creation; the use-case pre-check is only an optimization.
- `version BIGINT NOT NULL DEFAULT 0` — optimistic locking (`@Version` on the JPA entity, not in the domain).
- `created_at TIMESTAMPTZ NOT NULL` — matches `Instant` in the domain and is timezone-aware.

### `order_items`

- `id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY` — surrogate key; `OrderItem` has no identity in the domain.
- `order_id UUID NOT NULL`, FK → `orders(id)` (`fk_order_items_orders`), no cascade: there is no delete use case yet, and deleting an order with items should be a conscious decision.
- `product_id BIGINT NOT NULL`
- `quantity INTEGER NOT NULL CHECK (quantity > 0)`
- `unit_price NUMERIC(19,2) NOT NULL CHECK (unit_price >= 0)` — exact decimal, never `float`/`double`.
- `currency VARCHAR(3) NOT NULL` — needed to rebuild each item's `Money` (same `varchar` rationale as `orders.currency`).

Not persisted for now: the order `total` (derived from the items to avoid divergence; persisting it would be an optimization that needs its own decision, e.g. to sort/filter by total).

## Indexes

- `orders (customer_id)` — `index_orders_customer_id`: list filter by customer.
- `orders (status)` — `index_orders_status`: list filter by status.
- `orders (created_at)` — `index_orders_created_at`: default ordering and pagination.
- `order_items (order_id)` — `index_order_items_order_id`: PostgreSQL does not create an index for a foreign key automatically; needed to load items by order.

No composite index for now: a composite `(customer_id, status, created_at)` only helps queries that filter by its leftmost column (`customer_id`); queries filtering only by `status` or ordering by `created_at` would not use it. Composite indexes will be added when a real query justifies them.

## Consequences

### Positive

- Idempotency is enforced by the database under concurrency; the unique constraint complements the domain/application check.
- `numeric(19,2)` and `timestamptz` match the domain types (`Money`, `Instant`).
- Status values are validated at the database level; adding a new status requires a new migration (explicit and auditable).

### Negative

- Every index adds write cost; the three single-column indexes are justified by the planned queries.
- Not storing `total` means sorting/filtering by total would require aggregation/join later.
- `status` as varchar duplicates the domain enum values in the database check; they must be kept in sync when the state machine changes.

## Alternatives considered

- **Native Postgres `ENUM` for status**: more type safety in the database, but altering values is cumbersome and ties the schema to Postgres specifics.
- **Storing `total`**: avoids recomputation, but introduces a derived value that can drift from the items.
- **Composite primary key `(order_id, product_id)` on `order_items`**: fewer columns, but prevents two lines with the same product and complicates the JPA mapping.
- **`double`/`float` for money**: rejected due to precision issues.
