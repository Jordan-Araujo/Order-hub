package order.hub.domain.model;

public enum OrderStatus {
    PENDING,
    CONFIRMED,
    CANCELLED;

    public boolean isFinal() {
        return this != PENDING;
    }
}
