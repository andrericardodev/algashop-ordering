package com.algashop.ordering.domain.valueobject;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static com.algashop.ordering.domain.exception.ErrorMessages.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class FullNameTest {

    @Test
    void shouldTrimNames() {
        FullName fullName = new FullName("  John ", " Doe  ");

        assertThat(fullName.firstName()).isEqualTo("John");
        assertThat(fullName.lastName()).isEqualTo("Doe");
        assertThat(fullName).hasToString("John Doe");
    }

    @Test
    void shouldBeEqualWhenNamesAreEqual() {
        assertThat(new FullName("John", "Doe")).isEqualTo(new FullName(" John", "Doe "));
    }

    @Test
    void shouldFailWhenFirstNameIsNull() {
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new FullName(null, "Doe"))
                .withMessage(VALIDATION_ERROR_FIRST_NAME_IS_NULL);
    }

    @Test
    void shouldFailWhenLastNameIsNull() {
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new FullName("John", null))
                .withMessage(VALIDATION_ERROR_LAST_NAME_IS_NULL);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "   \t"})
    void shouldFailWhenFirstNameIsBlank(String firstName) {
        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> new FullName(firstName, "Doe"))
                .withMessage(VALIDATION_ERROR_FIRST_NAME_IS_BLANK);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "   \t"})
    void shouldFailWhenLastNameIsBlank(String lastName) {
        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> new FullName("John", lastName))
                .withMessage(VALIDATION_ERROR_LAST_NAME_IS_BLANK);
    }
}
