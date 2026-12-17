package order.hub.domain.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OrderStatusTest {

    @Test
    void pendingIsNotFinal() {
        assertThat(OrderStatus.PENDING.isFinal()).isFalse();
    }

    @Test
    void confirmedIsFinal() {
        assertThat(OrderStatus.CONFIRMED.isFinal()).isTrue();
    }

    @Test
    void cancelledIsFinal() {
        assertThat(OrderStatus.CANCELLED.isFinal()).isTrue();
    }
}
