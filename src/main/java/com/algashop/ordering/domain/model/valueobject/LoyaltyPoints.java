package com.algashop.ordering.domain.model.valueobject;

import java.util.Objects;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.*;

public record LoyaltyPoints(Integer value) implements Comparable<LoyaltyPoints> {

    public static final LoyaltyPoints ZERO = new LoyaltyPoints(0);

    public LoyaltyPoints {
        Objects.requireNonNull(value, VALIDATION_ERROR_LOYALTY_POINTS_IS_NULL);
        if (value < 0) {
            throw new IllegalArgumentException(VALIDATION_ERROR_LOYALTY_POINTS_CANNOT_BE_NEGATIVE);
        }
    }

    public LoyaltyPoints add(Integer points) {
        Objects.requireNonNull(points, VALIDATION_ERROR_LOYALTY_POINTS_IS_NULL);
        if (points <= 0) {
            throw new IllegalArgumentException(VALIDATION_ERROR_LOYALTY_POINTS_MUST_BE_POSITIVE);
        }
        return new LoyaltyPoints(Math.addExact(this.value, points));
    }

    public LoyaltyPoints add(LoyaltyPoints points) {
        Objects.requireNonNull(points, VALIDATION_ERROR_LOYALTY_POINTS_IS_NULL);
        return add(points.value());
    }

    @Override
    public int compareTo(LoyaltyPoints other) {
        return this.value.compareTo(other.value);
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
