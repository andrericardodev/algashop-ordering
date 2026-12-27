package com.algashop.ordering.domain.model.valueobject;

import org.junit.jupiter.api.Test;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class QuantityTest {

    @Test
    void shouldAddReturningNewInstance() {
        Quantity original = new Quantity(2);

        assertThat(original.add(new Quantity(3))).isEqualTo(new Quantity(5)).hasToString("5");
        assertThat(original).isEqualTo(new Quantity(2));
    }

    @Test
    void shouldCompareByValue() {
        assertThat(new Quantity(1)).isGreaterThan(Quantity.ZERO);
    }

    @Test
    void shouldFailWhenValueIsNull() {
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new Quantity(null))
                .withMessage(VALIDATION_ERROR_QUANTITY_IS_NULL);
    }

    @Test
    void shouldFailWhenValueIsNegative() {
        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> new Quantity(-1))
                .withMessage(VALIDATION_ERROR_QUANTITY_CANNOT_BE_NEGATIVE);
    }

    @Test
    void shouldFailOnOverflow() {
        Quantity max = new Quantity(Integer.MAX_VALUE);
        Quantity one = new Quantity(1);

        assertThatExceptionOfType(ArithmeticException.class).isThrownBy(() -> max.add(one));
    }
}
