package order.hub.domain.model;

import java.util.Objects;

public class OrderItem {

    private final Long productId;
    private final int quantity;
    private final Money unitPrice;

    public OrderItem(Long productId, int quantity, Money unitPrice) {
        Objects.requireNonNull(unitPrice, "UnitPrice");
        if(unitPrice.isNegative()) {
            throw new IllegalArgumentException("The value can't be negative");
        }
        if (quantity < 1) {
            throw new IllegalArgumentException("The quantity can't be less than one");
        }
        Objects.requireNonNull(productId, "ProductId");
        if (productId <= 0) {
            throw new IllegalArgumentException("The productId must be positive");
        }

        this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public Long getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public Money getUnitPrice() {
        return unitPrice;
    }

    public Money subtotal() {
        return unitPrice.multipliedBy(quantity);
    }

    @Override
    public String toString() {
        return "OrderItem: " +
                " productId=" + productId +
                ", quantity=" + quantity +
                ", unitPrice=" + unitPrice;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        OrderItem orderItem = (OrderItem) o;
        return quantity == orderItem.quantity && Objects.equals(productId, orderItem.productId) && Objects.equals(unitPrice, orderItem.unitPrice);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productId, quantity, unitPrice);
    }
}
