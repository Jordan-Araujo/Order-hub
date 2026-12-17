package order.hub.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Objects;

public final class Money {

    private final BigDecimal amount;
    private final Currency currency;

    public BigDecimal getAmount() {
        return amount;
    }

    public Currency getCurrency() {
        return currency;
    }

    public Money(BigDecimal amount, Currency currency) {
        Objects.requireNonNull(amount, "Amount");
        Objects.requireNonNull(currency, "Currency");

        var fractionDigits = currency.getDefaultFractionDigits();
        if (fractionDigits == -1) {
            throw new IllegalArgumentException("Pseudo-currencies are not allowed");
        }
        if(amount.scale() > fractionDigits) {
            throw new IllegalArgumentException("Amount has more than "+ fractionDigits +" decimal places");
        }
        this.amount = amount.setScale(fractionDigits, RoundingMode.UNNECESSARY);
        this.currency = currency;
    }

    public static Money zero(Currency currency) {
        return new Money(BigDecimal.ZERO, currency);
    }

    public Money plus(Money other) {
        requireSameCurrency(other);
        return new Money(this.amount.add(other.amount), this.currency);
    }

    public Money minus(Money other) {
        requireSameCurrency(other);
        return new Money(this.amount.subtract(other.amount), this.currency);
    }

    public Money multipliedBy(int multiplier) {
        return new Money(amount.multiply(BigDecimal.valueOf(multiplier)), this.currency);
    }

    public boolean isNegative() {
        return amount.signum() < 0;
    }

    public boolean isPositive() {
        return amount.signum() > 0;
    }

    public boolean isZero() {
        return amount.signum() == 0;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Money money)) return false;
        return amount.equals(money.amount) && currency.equals(money.currency);
    }

    @Override
    public int hashCode() {
        return Objects.hash(amount, currency);
    }

    @Override
    public String toString() {
        return "Amount=" + amount + " " + currency.getCurrencyCode();
    }

    private void requireSameCurrency(Money money) {
        Objects.requireNonNull(money);
        if(!this.currency.equals(money.currency)) {
            throw new IllegalArgumentException("Currencies differ, current: " + this.currency + " vs " + money.currency);
        }
    }
}
