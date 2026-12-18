package order.hub.adapter.out.persistence;

import jakarta.persistence.*;
import order.hub.domain.model.OrderStatus;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "orders")
public class OrderJpaEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    @Column(name = "customer_id", updatable = false, nullable = false)
    private UUID customerId;
    @Column(name = "idempotency_key", updatable = false, nullable = false)
    private String idempotencyKey;
    @Column(name = "created_at", updatable = false, nullable = false)
    private Instant createdAt;
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private OrderStatus status;
    @Version
    @Column(name = "version", nullable = false)
    private Long version;
    @Column(name = "currency", length = 3, nullable = false)
    private String currency;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<OrderItemJpaEntity> items = new ArrayList<>();

    protected OrderJpaEntity() {
    }

    protected OrderJpaEntity(UUID id, UUID customerId, String idempotencyKey, Instant createdAt,
                             OrderStatus status, Long version, String currency, List<OrderItemJpaEntity> items) {
        this.id = id;
        this.customerId = customerId;
        this.idempotencyKey = idempotencyKey;
        this.createdAt = createdAt;
        this.status = status;
        this.version = version;
        this.currency = currency;
    }

    protected void addItems(OrderItemJpaEntity item) {
        items.add(item);
        item.setOrder(this);
    }

    protected void updateStatus(OrderStatus status) {
        this.status = status;
    }

    protected UUID getId() {
        return id;
    }

    protected UUID getCustomerId() {
        return customerId;
    }

    protected String getIdempotencyKey() {
        return idempotencyKey;
    }

    protected Instant getCreatedAt() {
        return createdAt;
    }

    protected OrderStatus getStatus() {
        return status;
    }

    protected Long getVersion() {
        return version;
    }

    protected String getCurrency() {
        return currency;
    }

    protected List<OrderItemJpaEntity> getItems() {
        return items;
    }
}
