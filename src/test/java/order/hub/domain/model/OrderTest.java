package order.hub.domain.model;

import order.hub.domain.exception.InvalidOrderStateException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Arrays;
import java.util.Currency;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

class OrderTest {

    private static final Currency BRL = Currency.getInstance("BRL");
    private static final Currency USD = Currency.getInstance("USD");
    private static final UUID CUSTOMER_ID = UUID.randomUUID();
    private static final UUID ORDER_ID = UUID.randomUUID();
    private static final String IDEMPOTENCY_KEY = "idempotency-key-1";
    private static final Instant CREATED_AT = Instant.parse("2026-12-17T10:00:00Z");

    private static Money money(String amount, Currency currency) {
        return new Money(new BigDecimal(amount), currency);
    }

    private static OrderItem item(long productId, int quantity, String unitPrice) {
        return new OrderItem(productId, quantity, money(unitPrice, BRL));
    }

    @Nested
    @DisplayName("construction")
    class constructionTests {

        @Test
        void shouldCreateOrderWithTheGivenItems() {
            OrderItem first = item(1L, 2, "10.00");
            OrderItem second = item(2L, 1, "5.50");

            Order order = new Order(CUSTOMER_ID, IDEMPOTENCY_KEY, List.of(first, second));

            assertThat(order.total().getAmount()).isEqualTo(new BigDecimal("25.50"));
            assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
            assertThat(order.getId()).isNotNull();
            assertThat(order.getCreatedAt()).isNotNull();
            assertThat(order.getCustomerId()).isEqualTo(CUSTOMER_ID);
            assertThat(order.getIdempotencyKey()).isEqualTo(IDEMPOTENCY_KEY);
        }

        @Test
        void shouldThrowWhenCustomerIdIsNull() {
            assertThatNullPointerException()
                    .isThrownBy(() -> new Order(null, IDEMPOTENCY_KEY, List.of(item(1L, 1, "10.00"))))
                    .withMessage("customerId");
        }

        @Test
        void shouldThrowWhenIdempotencyKeyIsNull() {
            assertThatNullPointerException()
                    .isThrownBy(() -> new Order(CUSTOMER_ID, null, List.of(item(1L, 1, "10.00"))))
                    .withMessage("idempotencyKey");
        }

        @Test
        void shouldThrowWhenItemsIsNull() {
            assertThatNullPointerException()
                    .isThrownBy(() -> new Order(CUSTOMER_ID, IDEMPOTENCY_KEY, null))
                    .withMessage("items");
        }

        @Test
        void shouldThrowWhenItemsIsEmpty() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> new Order(CUSTOMER_ID, IDEMPOTENCY_KEY, List.of()))
                    .withMessage("Items should not be empty");
        }

        @Test
        void shouldRejectNullItemsInsideTheList() {
            assertThatNullPointerException()
                    .isThrownBy(() -> new Order(CUSTOMER_ID, IDEMPOTENCY_KEY, Arrays.asList(item(1L, 1, "10.00"), null)));
        }
    }

    @Nested
    @DisplayName("total")
    class totalTests {

        @Test
        void shouldSumTheSubtotalOfEveryItem() {
            Order order = new Order(CUSTOMER_ID, IDEMPOTENCY_KEY, List.of(
                    item(1L, 3, "10.50"),
                    item(2L, 2, "2.25"),
                    item(3L, 1, "0.10")
            ));

            Money total = order.total();

            assertThat(total.getAmount()).isEqualTo(new BigDecimal("36.10"));
            assertThat(total.getCurrency()).isEqualTo(BRL);
        }

        @Test
        void shouldUseTheCurrencyOfTheItems() {
            Order order = new Order(CUSTOMER_ID, IDEMPOTENCY_KEY, List.of(
                    new OrderItem(1L, 2, money("19.99", USD))
            ));

            assertThat(order.total().getCurrency()).isEqualTo(USD);
        }

        @Test
        void shouldReturnZeroWhenEveryItemIsFree() {
            Order order = new Order(CUSTOMER_ID, IDEMPOTENCY_KEY, List.of(item(1L, 5, "0.00")));

            Money total = order.total();

            assertThat(total.isZero()).isTrue();
            assertThat(total.getAmount()).isEqualTo(new BigDecimal("0.00"));
            assertThat(total.getCurrency()).isEqualTo(BRL);
        }

        @Test
        void shouldThrowWhenItemsHaveDifferentCurrencies() {
            List<OrderItem> items = List.of(
                    new OrderItem(1L, 1, money("10.00", BRL)),
                    new OrderItem(2L, 1, money("10.00", USD))
            );

            assertThatIllegalArgumentException()
                    .isThrownBy(() -> new Order(CUSTOMER_ID, IDEMPOTENCY_KEY, items))
                    .withMessage("Items should have the same currency");
        }
    }

    @Nested
    @DisplayName("state machine")
    class stateMachineTests {

        @Test
        void shouldStartPending() {
            Order order = new Order(CUSTOMER_ID, IDEMPOTENCY_KEY, List.of(item(1L, 1, "10.00")));

            assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
        }

        @Test
        void shouldConfirmWhenPending() {
            Order order = new Order(CUSTOMER_ID, IDEMPOTENCY_KEY, List.of(item(1L, 1, "10.00")));

            order.confirm();

            assertThat(order.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
        }

        @Test
        void shouldCancelWhenPending() {
            Order order = new Order(CUSTOMER_ID, IDEMPOTENCY_KEY, List.of(item(1L, 1, "10.00")));

            order.cancel();

            assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        }

        @Test
        void shouldThrowWhenConfirmingAConfirmedOrder() {
            Order order = new Order(CUSTOMER_ID, IDEMPOTENCY_KEY, List.of(item(1L, 1, "10.00")));
            order.confirm();

            assertThatThrownBy(order::confirm)
                    .isInstanceOf(InvalidOrderStateException.class)
                    .hasMessage("Cannot transition order from CONFIRMED to CONFIRMED");
        }

        @Test
        void shouldThrowWhenCancellingACancelledOrder() {
            Order order = new Order(CUSTOMER_ID, IDEMPOTENCY_KEY, List.of(item(1L, 1, "10.00")));
            order.cancel();

            assertThatThrownBy(order::cancel)
                    .isInstanceOf(InvalidOrderStateException.class)
                    .hasMessage("Cannot transition order from CANCELLED to CANCELLED");
        }

        @Test
        void shouldThrowWhenConfirmingACancelledOrder() {
            Order order = new Order(CUSTOMER_ID, IDEMPOTENCY_KEY, List.of(item(1L, 1, "10.00")));
            order.cancel();

            InvalidOrderStateException exception =
                    catchThrowableOfType(order::confirm, InvalidOrderStateException.class);

            assertThat(exception).hasMessage("Cannot transition order from CANCELLED to CONFIRMED");
            assertThat(exception.getCurrent()).isEqualTo(OrderStatus.CANCELLED);
            assertThat(exception.getExpected()).isEqualTo(OrderStatus.CONFIRMED);
        }
    }

    @Nested
    @DisplayName("reconstitution")
    class reconstitutionTests {

        @Test
        void shouldPreserveAllFieldsWhenReconstituting() {
            List<OrderItem> items = List.of(item(1L, 2, "10.00"), item(2L, 1, "5.50"));

            Order order = Order.reconstitute(
                    ORDER_ID, CUSTOMER_ID, IDEMPOTENCY_KEY, OrderStatus.CONFIRMED, CREATED_AT, items);

            assertThat(order.getId()).isEqualTo(ORDER_ID);
            assertThat(order.getCustomerId()).isEqualTo(CUSTOMER_ID);
            assertThat(order.getIdempotencyKey()).isEqualTo(IDEMPOTENCY_KEY);
            assertThat(order.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
            assertThat(order.getCreatedAt()).isEqualTo(CREATED_AT);
            assertThat(order.getItems()).containsExactlyElementsOf(items);
            assertThat(order.total().getAmount()).isEqualByComparingTo("25.50");
        }

        @Test
        void shouldPreserveCancelledStatus() {
            Order order = Order.reconstitute(
                    ORDER_ID, CUSTOMER_ID, IDEMPOTENCY_KEY, OrderStatus.CANCELLED, CREATED_AT,
                    List.of(item(1L, 1, "10.00")));

            assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        }

        @Test
        void shouldAllowConfirmingAReconstitutedPendingOrder() {
            Order order = Order.reconstitute(
                    ORDER_ID, CUSTOMER_ID, IDEMPOTENCY_KEY, OrderStatus.PENDING, CREATED_AT,
                    List.of(item(1L, 1, "10.00")));

            order.confirm();

            assertThat(order.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
        }

        @Test
        void shouldNotAllowCancellingAReconstitutedConfirmedOrder() {
            Order order = Order.reconstitute(
                    ORDER_ID, CUSTOMER_ID, IDEMPOTENCY_KEY, OrderStatus.CONFIRMED, CREATED_AT,
                    List.of(item(1L, 1, "10.00")));

            assertThatThrownBy(order::cancel)
                    .isInstanceOf(InvalidOrderStateException.class)
                    .hasMessage("Cannot transition order from CONFIRMED to CANCELLED");
        }

        @Test
        void shouldRejectEmptyItems() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> Order.reconstitute(
                            ORDER_ID, CUSTOMER_ID, IDEMPOTENCY_KEY, OrderStatus.PENDING, CREATED_AT, List.of()))
                    .withMessage("Items should not be empty");
        }

        @Test
        void shouldRejectItemsWithDifferentCurrencies() {
            List<OrderItem> items = List.of(
                    new OrderItem(1L, 1, money("10.00", BRL)),
                    new OrderItem(2L, 1, money("10.00", USD)));

            assertThatIllegalArgumentException()
                    .isThrownBy(() -> Order.reconstitute(
                            ORDER_ID, CUSTOMER_ID, IDEMPOTENCY_KEY, OrderStatus.PENDING, CREATED_AT, items))
                    .withMessage("Items should have the same currency");
        }

        @Test
        void shouldThrowWhenIdIsNull() {
            assertThatNullPointerException()
                    .isThrownBy(() -> Order.reconstitute(
                            null, CUSTOMER_ID, IDEMPOTENCY_KEY, OrderStatus.PENDING, CREATED_AT,
                            List.of(item(1L, 1, "10.00"))))
                    .withMessage("idOrder");
        }

        @Test
        void shouldThrowWhenStatusIsNull() {
            assertThatNullPointerException()
                    .isThrownBy(() -> Order.reconstitute(
                            ORDER_ID, CUSTOMER_ID, IDEMPOTENCY_KEY, null, CREATED_AT,
                            List.of(item(1L, 1, "10.00"))))
                    .withMessage("status");
        }

        @Test
        void shouldThrowWhenCreatedAtIsNull() {
            assertThatNullPointerException()
                    .isThrownBy(() -> Order.reconstitute(
                            ORDER_ID, CUSTOMER_ID, IDEMPOTENCY_KEY, OrderStatus.PENDING, null,
                            List.of(item(1L, 1, "10.00"))))
                    .withMessage("createdAt");
        }
    }
}
