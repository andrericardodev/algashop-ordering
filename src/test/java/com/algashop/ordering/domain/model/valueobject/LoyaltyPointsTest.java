package com.algashop.ordering.domain.model.valueobject;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class LoyaltyPointsTest {

    @Test
    void shouldAcceptZero() {
        assertThat(new LoyaltyPoints(0)).isEqualTo(LoyaltyPoints.ZERO);
    }

    @Test
    void shouldUseValueAsStringRepresentation() {
        assertThat(new LoyaltyPoints(15)).hasToString("15");
    }

    @Test
    void shouldAddPointsReturningNewInstance() {
        LoyaltyPoints original = new LoyaltyPoints(15);

        LoyaltyPoints result = original.add(new LoyaltyPoints(10)).add(5);

        assertThat(result).isEqualTo(new LoyaltyPoints(30));
        assertThat(original).isEqualTo(new LoyaltyPoints(15));
    }

    @Test
    void shouldCompareByValue() {
        assertThat(new LoyaltyPoints(10)).isGreaterThan(new LoyaltyPoints(5));
        assertThat(LoyaltyPoints.ZERO).isLessThan(new LoyaltyPoints(1));
    }

    @Test
    void shouldFailWhenValueIsNull() {
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new LoyaltyPoints(null))
                .withMessage(VALIDATION_ERROR_LOYALTY_POINTS_IS_NULL);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, -100, Integer.MIN_VALUE})
    void shouldFailWhenValueIsNegative(int value) {
        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> new LoyaltyPoints(value))
                .withMessage(VALIDATION_ERROR_LOYALTY_POINTS_CANNOT_BE_NEGATIVE);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, Integer.MIN_VALUE})
    void shouldFailWhenAddingNonPositivePoints(int points) {
        LoyaltyPoints loyaltyPoints = new LoyaltyPoints(15);

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> loyaltyPoints.add(points))
                .withMessage(VALIDATION_ERROR_LOYALTY_POINTS_MUST_BE_POSITIVE);
    }

    @Test
    void shouldFailWhenAddingNull() {
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> LoyaltyPoints.ZERO.add((LoyaltyPoints) null))
                .withMessage(VALIDATION_ERROR_LOYALTY_POINTS_IS_NULL);
    }

    @Test
    void shouldFailOnOverflow() {
        LoyaltyPoints max = new LoyaltyPoints(Integer.MAX_VALUE);

        assertThatExceptionOfType(ArithmeticException.class)
                .isThrownBy(() -> max.add(1));
    }
}
