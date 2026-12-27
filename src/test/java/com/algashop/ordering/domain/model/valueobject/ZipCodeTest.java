package com.algashop.ordering.domain.model.valueobject;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.VALIDATION_ERROR_ZIP_CODE_IS_INVALID;
import static com.algashop.ordering.domain.model.exception.ErrorMessages.VALIDATION_ERROR_ZIP_CODE_IS_NULL;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class ZipCodeTest {

    @Test
    void shouldBeEqualWhenValuesAreEqual() {
        assertThat(new ZipCode(" 12345 "))
                .isEqualTo(new ZipCode("12345"))
                .hasToString("12345");
    }

    @Test
    void shouldFailWhenValueIsNull() {
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new ZipCode(null))
                .withMessage(VALIDATION_ERROR_ZIP_CODE_IS_NULL);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "1234", "123456", "12a45", "12 345"})
    void shouldFailWhenValueIsInvalid(String value) {
        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> new ZipCode(value))
                .withMessage(VALIDATION_ERROR_ZIP_CODE_IS_INVALID);
    }
}
