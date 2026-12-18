CREATE TABLE orders (
id UUID PRIMARY KEY,
customer_id UUID NOT NULL,
status VARCHAR(20) NOT NULL CONSTRAINT ck_orders_status CHECK (status IN ('PENDING', 'CONFIRMED', 'CANCELLED')),
currency VARCHAR(3) NOT NULL,
idempotency_key VARCHAR(255) CONSTRAINT uk_orders_idempotency_key UNIQUE NOT NULL,
version BIGINT NOT NULL DEFAULT 0,
created_at TIMESTAMPTZ NOT NULL);

CREATE TABLE order_items (
id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
order_id UUID NOT NULL,
product_id BIGINT NOT NULL,
quantity INTEGER NOT NULL CHECK (quantity > 0),
unit_price NUMERIC(19,2) NOT NULL CHECK (unit_price >= 0),
currency VARCHAR(3) NOT NULL,
CONSTRAINT fk_order_items_orders
FOREIGN KEY (order_id)
REFERENCES orders(id));

CREATE INDEX index_orders_customer_id
ON orders (customer_id);

CREATE INDEX index_orders_status
ON orders (status);

CREATE INDEX index_orders_created_at
ON orders (created_at);

CREATE INDEX index_order_items_order_id
ON order_items (order_id);