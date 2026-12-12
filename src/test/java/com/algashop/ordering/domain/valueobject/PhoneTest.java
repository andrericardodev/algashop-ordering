package com.algashop.ordering.domain.valueobject;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static com.algashop.ordering.domain.exception.ErrorMessages.VALIDATION_ERROR_PHONE_IS_BLANK;
import static com.algashop.ordering.domain.exception.ErrorMessages.VALIDATION_ERROR_PHONE_IS_NULL;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class PhoneTest {

    @Test
    void shouldBeEqualWhenValuesAreEqual() {
        Phone value = new Phone("123-45-6789");

        assertThat(value)
                .isEqualTo(new Phone("123-45-6789"))
                .hasToString("123-45-6789");
    }

    @Test
    void shouldTrimValue() {
        Phone value = new Phone("  123-45-6789 \t");

        assertThat(value.value()).isEqualTo("123-45-6789");
        assertThat(value).hasToString("123-45-6789");
    }

    @Test
    void shouldBeEqualWhenValuesDifferOnlyBySurroundingWhitespace() {
        assertThat(new Phone(" 123-45-6789")).isEqualTo(new Phone("123-45-6789 "));
    }

    @Test
    void shouldFailWhenValueIsNull() {
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new Phone(null))
                .withMessage(VALIDATION_ERROR_PHONE_IS_NULL);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "   \t"})
    void shouldFailWhenValueIsBlank(String value) {
        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> new Phone(value))
                .withMessage(VALIDATION_ERROR_PHONE_IS_BLANK);
    }
}
