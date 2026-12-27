package com.algashop.ordering.domain.model.valueobject;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.VALIDATION_ERROR_EMAIL_IS_INVALID;
import static com.algashop.ordering.domain.model.exception.ErrorMessages.VALIDATION_ERROR_EMAIL_IS_NULL;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class EmailTest {

    @Test
    void shouldCreateValidEmail() {
        Email email = new Email("john.doe@gmail.com");

        assertThat(email.value()).isEqualTo("john.doe@gmail.com");
        assertThat(email)
                .isEqualTo(new Email("john.doe@gmail.com"))
                .hasToString("john.doe@gmail.com");
    }

    @Test
    void shouldFailWhenValueIsNull() {
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new Email(null))
                .withMessage(VALIDATION_ERROR_EMAIL_IS_NULL);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "  ", "invalid", "john@", "@gmail.com", "john doe@gmail.com", "john@gmail"})
    void shouldFailWhenValueIsInvalid(String value) {
        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> new Email(value))
                .withMessage(VALIDATION_ERROR_EMAIL_IS_INVALID);
    }
}
