package com.algashop.ordering.domain.model.valueobject;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.*;

public record Money(BigDecimal value) implements Comparable<Money> {

    private static final int SCALE = 2;
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_EVEN;

    public static final Money ZERO = new Money(BigDecimal.ZERO);

    public Money {
        Objects.requireNonNull(value, VALIDATION_ERROR_MONEY_IS_NULL);
        if (value.signum() < 0) {
            throw new IllegalArgumentException(VALIDATION_ERROR_MONEY_CANNOT_BE_NEGATIVE);
        }
        value = value.setScale(SCALE, ROUNDING_MODE);
    }

    public Money(String value) {
        this(new BigDecimal(Objects.requireNonNull(value, VALIDATION_ERROR_MONEY_IS_NULL)));
    }

    public Money add(Money other) {
        Objects.requireNonNull(other, VALIDATION_ERROR_MONEY_IS_NULL);
        return new Money(this.value.add(other.value));
    }

    public Money multiply(Quantity quantity) {
        Objects.requireNonNull(quantity, VALIDATION_ERROR_QUANTITY_IS_NULL);
        if (quantity.compareTo(Quantity.ZERO) <= 0) {
            throw new IllegalArgumentException(VALIDATION_ERROR_QUANTITY_MUST_BE_POSITIVE);
        }
        return new Money(this.value.multiply(BigDecimal.valueOf(quantity.value())));
    }

    public Money divide(Money other) {
        Objects.requireNonNull(other, VALIDATION_ERROR_MONEY_IS_NULL);
        if (other.value.signum() == 0) {
            throw new IllegalArgumentException(VALIDATION_ERROR_MONEY_CANNOT_BE_DIVIDED_BY_ZERO);
        }
        return new Money(this.value.divide(other.value, SCALE, ROUNDING_MODE));
    }

    @Override
    public int compareTo(Money other) {
        return this.value.compareTo(other.value);
    }

    @Override
    public String toString() {
        return value.toPlainString();
    }
}
