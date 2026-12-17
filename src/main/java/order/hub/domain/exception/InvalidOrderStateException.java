package order.hub.domain.exception;

import order.hub.domain.model.OrderStatus;

public class InvalidOrderStateException extends RuntimeException{

    private final OrderStatus current;
    private final OrderStatus expected;

    public InvalidOrderStateException(OrderStatus current, OrderStatus target) {
        super("Cannot transition order from " + current + " to " + target);
        this.current = current;
        this.expected = target;
    }

    public OrderStatus getCurrent() {
        return current;
    }

    public OrderStatus getExpected() {
        return expected;
    }
}