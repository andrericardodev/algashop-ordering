package com.algashop.ordering.domain.model.valueobject;

import java.util.Objects;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.VALIDATION_ERROR_QUANTITY_CANNOT_BE_NEGATIVE;
import static com.algashop.ordering.domain.model.exception.ErrorMessages.VALIDATION_ERROR_QUANTITY_IS_NULL;

public record Quantity(Integer value) implements Comparable<Quantity> {

    public static final Quantity ZERO = new Quantity(0);

    public Quantity {
        Objects.requireNonNull(value, VALIDATION_ERROR_QUANTITY_IS_NULL);
        if (value < 0) {
            throw new IllegalArgumentException(VALIDATION_ERROR_QUANTITY_CANNOT_BE_NEGATIVE);
        }
    }

    public Quantity add(Quantity other) {
        Objects.requireNonNull(other, VALIDATION_ERROR_QUANTITY_IS_NULL);
        return new Quantity(Math.addExact(this.value, other.value));
    }

    @Override
    public int compareTo(Quantity other) {
        return this.value.compareTo(other.value);
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
