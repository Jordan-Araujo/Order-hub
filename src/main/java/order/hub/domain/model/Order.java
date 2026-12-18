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
        this(customerId, idempotencyKey, items, UUID.randomUUID(), OrderStatus.PENDING, Instant.now());
    }

    public static Order reconstitute(UUID idOrder, UUID customerId, String idempotencyKey,
                                     OrderStatus status, Instant createdAt, List<OrderItem> items) {
        return new Order(customerId, idempotencyKey, items, idOrder, status, createdAt);
    }

    private Order(UUID customerId, String idempotencyKey, List<OrderItem> items,
                  UUID idOrder, OrderStatus status, Instant createdAt) {
        validateParams(customerId, idempotencyKey, items, idOrder, status, createdAt);
        this.idempotencyKey = idempotencyKey;
        this.items = List.copyOf(items);
        this.customerId = customerId;
        this.id = idOrder;
        this.status = status;
        this.createdAt = createdAt;
        this.currency = items.getFirst().getUnitPrice().getCurrency();
    }

    private static void validateParams(UUID customerId, String idempotencyKey, List<OrderItem> items,
                                       UUID idOrder, OrderStatus status, Instant createdAt) {
        Objects.requireNonNull(customerId, "customerId");
        Objects.requireNonNull(items, "items");
        Objects.requireNonNull(idempotencyKey, "idempotencyKey");
        Objects.requireNonNull(idOrder, "idOrder");
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(createdAt, "createdAt");
        if (items.isEmpty()) {
            throw new IllegalArgumentException("Items should not be empty");
        }
        var currency = items.getFirst().getUnitPrice().getCurrency();
        if(items.stream().anyMatch(item -> !item.getUnitPrice().getCurrency().equals(currency))) {
            throw new IllegalArgumentException("Items should have the same currency");
        }
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public Currency getCurrency() {
        return currency;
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
