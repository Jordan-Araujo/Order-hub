package order.hub.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;

import static org.assertj.core.api.Assertions.*;

class OrderItemTest {

    private static final Currency BRL = Currency.getInstance("BRL");

    private static Money money(String amount) {
        return new Money(new BigDecimal(amount), BRL);
    }

    @Nested
    @DisplayName("construction")
    class constructionTests {

        @Test
        void shouldCreateItemWithGivenValues() {
            OrderItem item = new OrderItem(1L, 3, money("10.50"));

            assertThat(item.getProductId()).isEqualTo(1L);
            assertThat(item.getQuantity()).isEqualTo(3);
            assertThat(item.getUnitPrice()).isEqualTo(money("10.50"));
        }

        @Test
        void shouldAcceptZeroUnitPrice() {
            OrderItem item = new OrderItem(1L, 1, money("0.00"));

            assertThat(item.getUnitPrice().isZero()).isTrue();
        }

        @Test
        void shouldThrowWhenUnitPriceIsNull() {
            assertThatNullPointerException()
                    .isThrownBy(() -> new OrderItem(1L, 1, null))
                    .withMessage("UnitPrice");
        }

        @Test
        void shouldThrowWhenUnitPriceIsNegative() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> new OrderItem(1L, 1, money("-0.01")))
                    .withMessage("The value can't be negative");
        }

        @Test
        void shouldThrowWhenQuantityIsZero() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> new OrderItem(1L, 0, money("10.00")))
                    .withMessage("The quantity can't be less than one");
        }

        @Test
        void shouldThrowWhenQuantityIsNegative() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> new OrderItem(1L, -1, money("10.00")))
                    .withMessage("The quantity can't be less than one");
        }

        @Test
        void shouldThrowWhenProductIdIsNull() {
            assertThatNullPointerException()
                    .isThrownBy(() -> new OrderItem(null, 1, money("10.00")))
                    .withMessage("ProductId");
        }

        @Test
        void shouldThrowWhenProductIdIsZero() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> new OrderItem(0L, 1, money("10.00")))
                    .withMessage("The productId must be positive");
        }

        @Test
        void shouldThrowWhenProductIdIsNegative() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> new OrderItem(-1L, 1, money("10.00")))
                    .withMessage("The productId must be positive");
        }
    }

    @Nested
    @DisplayName("subtotal")
    class subtotalTests {

        @Test
        void shouldMultiplyUnitPriceByQuantity() {
            OrderItem item = new OrderItem(1L, 3, money("10.50"));

            Money subtotal = item.subtotal();

            assertThat(subtotal.getAmount()).isEqualTo(new BigDecimal("31.50"));
            assertThat(subtotal.getCurrency()).isEqualTo(BRL);
        }

        @Test
        void shouldReturnUnitPriceWhenQuantityIsOne() {
            OrderItem item = new OrderItem(1L, 1, money("10.50"));

            assertThat(item.subtotal()).isEqualTo(money("10.50"));
        }
    }

    @Nested
    @DisplayName("equality")
    class equalityTests {

        @Test
        void shouldBeEqualWhenAllValuesAreTheSame() {
            OrderItem first = new OrderItem(1L, 3, money("10.50"));
            OrderItem second = new OrderItem(1L, 3, money("10.50"));

            assertThat(first).isEqualTo(second);
            assertThat(first).hasSameHashCodeAs(second);
        }

        @Test
        void shouldNotBeEqualWhenProductIdDiffers() {
            OrderItem first = new OrderItem(1L, 3, money("10.50"));
            OrderItem second = new OrderItem(2L, 3, money("10.50"));

            assertThat(first).isNotEqualTo(second);
        }

        @Test
        void shouldNotBeEqualWhenQuantityDiffers() {
            OrderItem first = new OrderItem(1L, 3, money("10.50"));
            OrderItem second = new OrderItem(1L, 4, money("10.50"));

            assertThat(first).isNotEqualTo(second);
        }

        @Test
        void shouldNotBeEqualWhenUnitPriceDiffers() {
            OrderItem first = new OrderItem(1L, 3, money("10.50"));
            OrderItem second = new OrderItem(1L, 3, money("10.51"));

            assertThat(first).isNotEqualTo(second);
        }

        @Test
        void shouldNotBeEqualToNullOrOtherTypes() {
            OrderItem item = new OrderItem(1L, 3, money("10.50"));

            assertThat(item).isNotEqualTo(null);
            assertThat(item).isNotEqualTo("item");
        }
    }

    @Nested
    @DisplayName("toString")
    class toStringTests {

        @Test
        void shouldDescribeAllFields() {
            OrderItem item = new OrderItem(1L, 3, money("10.50"));

            assertThat(item).hasToString("OrderItem:  productId=1, quantity=3, unitPrice=Amount=10.50 BRL");
        }
    }
}
