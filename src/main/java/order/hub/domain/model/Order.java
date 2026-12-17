package order.hub.domain.model;

import order.hub.domain.exception.InvalidOrderStateException;

import java.time.Instant;
import java.util.*;

public class Order {

    private final UUID id;
    private final UUID customerId;
    private final Instant createdAt;
    private final String idempotencyKey;
    private OrderStatus status;
    private final Currency currency;
    private final List<OrderItem> items;

    public Order(UUID customerId, String idempotencyKey, List<OrderItem> items) {
        Objects.requireNonNull(customerId, "customerId");
        Objects.requireNonNull(items, "items");
        Objects.requireNonNull(idempotencyKey, "idempotencyKey");
        if (items.isEmpty()) {
            throw new IllegalArgumentException("Items should not be empty");
        }
        this.currency = items.getFirst().getUnitPrice().getCurrency();
        if(items.stream().anyMatch(item -> !item.getUnitPrice().getCurrency().equals(currency))) {
            throw new IllegalArgumentException("Items should have the same currency");
        }
        this.idempotencyKey = idempotencyKey;
        this.items = List.copyOf(items);
        this.status = OrderStatus.PENDING;
        this.customerId = customerId;
        this.createdAt = Instant.now();
        this.id = UUID.randomUUID();
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public UUID getId() {
        return id;
    }

    public UUID getCustomerId() {
        return customerId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void confirm() {
        if (status.isFinal()) {
            throw new InvalidOrderStateException(status, OrderStatus.CONFIRMED);
        }
        this.status = OrderStatus.CONFIRMED;
    }

    public void cancel() {
        if (status.isFinal()) {
            throw new InvalidOrderStateException(status, OrderStatus.CANCELLED);
        }
        this.status = OrderStatus.CANCELLED;
    }

    public Money total() {
        return items.stream().map(OrderItem::subtotal)
                .reduce(Money.zero(currency), Money::plus);
    }
}
