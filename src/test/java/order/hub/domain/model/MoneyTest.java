package order.hub.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;

import static org.assertj.core.api.Assertions.*;

class MoneyTest {

    private static final Currency BRL = Currency.getInstance("BRL");
    private static final Currency USD = Currency.getInstance("USD");
    private static final Currency JPY = Currency.getInstance("JPY");

    @Nested
    @DisplayName("construction")
    class constructionTests {

        @Test
        void shouldCreateMoneyWithGivenAmountAndCurrency() {
            Money money = new Money(new BigDecimal("10.50"), BRL);

            assertThat(money.getAmount()).isEqualTo(new BigDecimal("10.50"));
            assertThat(money.getCurrency()).isEqualTo(BRL);
        }

        @Test
        void shouldPadAmountToCurrencyFractionDigits() {
            Money money = new Money(new BigDecimal("10"), BRL);

            assertThat(money.getAmount()).isEqualTo(new BigDecimal("10.00"));
            assertThat(money.getAmount().scale()).isEqualTo(2);
        }

        @Test
        void shouldAcceptAmountWithoutDecimalPlacesForZeroFractionCurrency() {
            Money money = new Money(new BigDecimal("1000"), JPY);

            assertThat(money.getAmount()).isEqualTo(new BigDecimal("1000"));
            assertThat(money.getAmount().scale()).isEqualTo(0);
        }

        @Test
        void shouldThrowWhenAmountIsNull() {
            assertThatNullPointerException()
                    .isThrownBy(() -> new Money(null, BRL))
                    .withMessage("Amount");
        }

        @Test
        void shouldThrowWhenCurrencyIsNull() {
            assertThatNullPointerException()
                    .isThrownBy(() -> new Money(BigDecimal.ONE, null))
                    .withMessage("Currency");
        }

        @Test
        void shouldThrowWhenCurrencyIsPseudoCurrency() {
            Currency pseudoCurrency = Currency.getInstance("XXX");

            assertThatIllegalArgumentException()
                    .isThrownBy(() -> new Money(BigDecimal.ONE, pseudoCurrency))
                    .withMessage("Pseudo-currencies are not allowed");
        }

        @Test
        void shouldThrowWhenAmountHasMoreDecimalPlacesThanCurrencyAllows() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> new Money(new BigDecimal("10.123"), BRL))
                    .withMessage("Amount has more than 2 decimal places");
        }

        @Test
        void shouldThrowWhenAmountHasDecimalPlacesForZeroFractionCurrency() {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> new Money(new BigDecimal("10.5"), JPY))
                    .withMessage("Amount has more than 0 decimal places");
        }
    }

    @Nested
    @DisplayName("zero")
    class zeroTests {

        @Test
        void shouldCreateZeroMoneyInTheGivenCurrency() {
            Money money = Money.zero(USD);

            assertThat(money.getAmount()).isEqualTo(new BigDecimal("0.00"));
            assertThat(money.getCurrency()).isEqualTo(USD);
            assertThat(money.isZero()).isTrue();
        }
    }

    @Nested
    @DisplayName("plus")
    class plusTests {

        @Test
        void shouldReturnTheSumOfTwoAmounts() {
            Money ten = new Money(new BigDecimal("10.00"), BRL);
            Money five = new Money(new BigDecimal("5.50"), BRL);

            Money result = ten.plus(five);

            assertThat(result.getAmount()).isEqualTo(new BigDecimal("15.50"));
            assertThat(result.getCurrency()).isEqualTo(BRL);
        }

        @Test
        void shouldNotMutateTheOperands() {
            Money ten = new Money(new BigDecimal("10.00"), BRL);
            Money five = new Money(new BigDecimal("5.50"), BRL);

            ten.plus(five);

            assertThat(ten.getAmount()).isEqualTo(new BigDecimal("10.00"));
            assertThat(five.getAmount()).isEqualTo(new BigDecimal("5.50"));
        }

        @Test
        void shouldThrowWhenCurrenciesDiffer() {
            Money brl = new Money(new BigDecimal("10.00"), BRL);
            Money usd = new Money(new BigDecimal("10.00"), USD);

            assertThatIllegalArgumentException()
                    .isThrownBy(() -> brl.plus(usd))
                    .withMessageContaining("Currencies differ");
        }

        @Test
        void shouldThrowWhenOtherIsNull() {
            Money money = new Money(new BigDecimal("10.00"), BRL);

            assertThatNullPointerException()
                    .isThrownBy(() -> money.plus(null));
        }
    }

    @Nested
    @DisplayName("minus")
    class minusTests {

        @Test
        void shouldReturnTheDifferenceOfTwoAmounts() {
            Money ten = new Money(new BigDecimal("10.00"), BRL);
            Money five = new Money(new BigDecimal("5.50"), BRL);

            Money result = ten.minus(five);

            assertThat(result.getAmount()).isEqualTo(new BigDecimal("4.50"));
            assertThat(result.getCurrency()).isEqualTo(BRL);
        }

        @Test
        void shouldAllowNegativeResult() {
            Money five = new Money(new BigDecimal("5.00"), BRL);
            Money ten = new Money(new BigDecimal("10.00"), BRL);

            Money result = five.minus(ten);

            assertThat(result.isNegative()).isTrue();
            assertThat(result.getAmount()).isEqualTo(new BigDecimal("-5.00"));
        }

        @Test
        void shouldThrowWhenCurrenciesDiffer() {
            Money brl = new Money(new BigDecimal("10.00"), BRL);
            Money usd = new Money(new BigDecimal("10.00"), USD);

            assertThatIllegalArgumentException()
                    .isThrownBy(() -> brl.minus(usd))
                    .withMessageContaining("Currencies differ");
        }
    }

    @Nested
    @DisplayName("multipliedBy")
    class multipliedByTests {

        @Test
        void shouldMultiplyTheAmount() {
            Money money = new Money(new BigDecimal("10.50"), BRL);

            Money result = money.multipliedBy(3);

            assertThat(result.getAmount()).isEqualTo(new BigDecimal("31.50"));
            assertThat(result.getCurrency()).isEqualTo(BRL);
        }

        @Test
        void shouldReturnZeroWhenMultiplierIsZero() {
            Money money = new Money(new BigDecimal("10.50"), BRL);

            Money result = money.multipliedBy(0);

            assertThat(result.isZero()).isTrue();
            assertThat(result.getAmount()).isEqualTo(new BigDecimal("0.00"));
        }
    }

    @Nested
    @DisplayName("isNegative Tests")
    class isNegativeTests {
        @Test
        void shouldReturnTrueWhenAmountIsNegative() {
            Money money = new Money(BigDecimal.valueOf(-1000), Currency.getInstance("BRL"));

            boolean result = money.isNegative();

            assertThat(result).isTrue();
        }

        @Test
        void shouldReturnFalseWhenAmountIsNotNegative() {
            Money money = new Money(BigDecimal.valueOf(1000), Currency.getInstance("USD"));

            boolean result = money.isNegative();

            assertThat(result).isFalse();
        }
    }

    @Nested
    @DisplayName("isPositive")
    class isPositiveTests {

        @Test
        void shouldReturnTrueWhenAmountIsPositive() {
            Money money = new Money(new BigDecimal("0.01"), BRL);

            assertThat(money.isPositive()).isTrue();
        }

        @Test
        void shouldReturnFalseWhenAmountIsZero() {
            Money money = Money.zero(BRL);

            assertThat(money.isPositive()).isFalse();
        }
    }

    @Nested
    @DisplayName("isZero")
    class isZeroTests {

        @Test
        void shouldReturnTrueWhenAmountIsZero() {
            Money money = new Money(BigDecimal.ZERO, BRL);

            assertThat(money.isZero()).isTrue();
        }

        @Test
        void shouldReturnFalseWhenAmountIsNotZero() {
            Money money = new Money(new BigDecimal("0.01"), BRL);

            assertThat(money.isZero()).isFalse();
        }
    }

    @Nested
    @DisplayName("equality")
    class equalityTests {

        @Test
        void shouldBeEqualWhenAmountAndCurrencyAreTheSame() {
            Money first = new Money(new BigDecimal("10.00"), BRL);
            Money second = new Money(new BigDecimal("10.00"), BRL);

            assertThat(first).isEqualTo(second);
            assertThat(first).hasSameHashCodeAs(second);
        }

        @Test
        void shouldBeEqualIgnoringTheInputScale() {
            Money withoutDecimals = new Money(new BigDecimal("10"), BRL);
            Money withDecimals = new Money(new BigDecimal("10.00"), BRL);

            assertThat(withoutDecimals).isEqualTo(withDecimals);
        }

        @Test
        void shouldNotBeEqualWhenAmountsDiffer() {
            Money first = new Money(new BigDecimal("10.00"), BRL);
            Money second = new Money(new BigDecimal("10.01"), BRL);

            assertThat(first).isNotEqualTo(second);
        }

        @Test
        void shouldNotBeEqualWhenCurrenciesDiffer() {
            Money first = new Money(new BigDecimal("10.00"), BRL);
            Money second = new Money(new BigDecimal("10.00"), USD);

            assertThat(first).isNotEqualTo(second);
        }

        @Test
        void shouldNotBeEqualToNullOrOtherTypes() {
            Money money = new Money(new BigDecimal("10.00"), BRL);

            assertThat(money).isNotEqualTo(null);
            assertThat(money).isNotEqualTo("10.00 BRL");
        }
    }

    @Nested
    @DisplayName("toString")
    class toStringTests {

        @Test
        void shouldDescribeAmountAndCurrencyCode() {
            Money money = new Money(new BigDecimal("10.50"), BRL);

            assertThat(money).hasToString("Amount=10.50 BRL");
        }
    }
}
