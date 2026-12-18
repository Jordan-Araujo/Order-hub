package order.hub.adapter.out.persistence;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
public class OrderItemJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;
    @Column(name = "product_id", nullable = false, updatable = false)
    private Long productId;
    @Column(name = "quantity", nullable = false)
    private Integer quantity;
    @Column(name = "unit_price", precision = 19, scale = 2, nullable = false)
    private BigDecimal unitPrice;
    @Column(name = "currency", length = 3, nullable = false)
    private String currency;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private OrderJpaEntity order;

    protected OrderItemJpaEntity() {
    }

    protected OrderItemJpaEntity(Long productId, Integer quantity, BigDecimal unitPrice,
                                 String currency, OrderJpaEntity order) {
        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.currency = currency;
        this.order = order;
    }

    protected void setOrder(OrderJpaEntity orderJpaEntity) {
        order = orderJpaEntity;
    }

    protected Long getId() {
        return id;
    }

    protected Long getProductId() {
        return productId;
    }

    protected Integer getQuantity() {
        return quantity;
    }

    protected BigDecimal getUnitPrice() {
        return unitPrice;
    }

    protected String getCurrency() {
        return currency;
    }

    protected OrderJpaEntity getOrder() {
        return order;
    }
}
