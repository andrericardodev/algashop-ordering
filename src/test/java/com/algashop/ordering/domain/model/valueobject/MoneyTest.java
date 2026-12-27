package com.algashop.ordering.domain.model.valueobject;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class MoneyTest {

    @ParameterizedTest
    @CsvSource({"10, 10.00", "10.005, 10.00", "10.015, 10.02", "10.019, 10.02"})
    void shouldNormalizeToTwoDecimalPlaces(String value, String expected) {
        assertThat(new Money(value)).hasToString(expected);
    }

    @Test
    void shouldBeEqualRegardlessOfInputScale() {
        assertThat(new Money("10")).isEqualTo(new Money(new BigDecimal("10.000")));
    }

    @Test
    void shouldAdd() {
        assertThat(new Money("10.50").add(new Money("0.75"))).isEqualTo(new Money("11.25"));
    }

    @Test
    void shouldMultiplyByQuantity() {
        assertThat(new Money("10.50").multiply(new Quantity(3))).isEqualTo(new Money("31.50"));
    }

    @Test
    void shouldFailWhenMultiplyingByInvalidQuantity() {
        Money money = new Money("10.50");

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> money.multiply(Quantity.ZERO))
                .withMessage(VALIDATION_ERROR_QUANTITY_MUST_BE_POSITIVE);
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> money.multiply(null))
                .withMessage(VALIDATION_ERROR_QUANTITY_IS_NULL);
    }

    @ParameterizedTest
    @CsvSource({"10, 4, 2.50", "10, 3, 3.33", "0.01, 2, 0.00", "0.03, 2, 0.02", "0, 5, 0.00"})
    void shouldDivideRoundingHalfEven(String dividend, String divisor, String expected) {
        assertThat(new Money(dividend).divide(new Money(divisor))).hasToString(expected);
    }

    @Test
    void shouldFailWhenDividingByZeroOrNull() {
        Money money = new Money("10.50");

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> money.divide(Money.ZERO))
                .withMessage(VALIDATION_ERROR_MONEY_CANNOT_BE_DIVIDED_BY_ZERO);
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> money.divide(null))
                .withMessage(VALIDATION_ERROR_MONEY_IS_NULL);
    }

    @Test
    void shouldCompareByValue() {
        assertThat(new Money("0.01")).isGreaterThan(Money.ZERO);
    }

    @Test
    void shouldFailWhenValueIsNull() {
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new Money((BigDecimal) null))
                .withMessage(VALIDATION_ERROR_MONEY_IS_NULL);
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new Money((String) null))
                .withMessage(VALIDATION_ERROR_MONEY_IS_NULL);
    }

    @ParameterizedTest
    @ValueSource(strings = {"-0.001", "-1"})
    void shouldFailWhenValueIsNegative(String value) {
        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> new Money(value))
                .withMessage(VALIDATION_ERROR_MONEY_CANNOT_BE_NEGATIVE);
    }
}
