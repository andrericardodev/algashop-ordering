package com.algashop.ordering.domain.model.valueobject;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class ProductNameTest {

    @Test
    void shouldTrimValue() {
        assertThat(new ProductName("  Notebook ")).isEqualTo(new ProductName("Notebook")).hasToString("Notebook");
    }

    @Test
    void shouldFailWhenValueIsNull() {
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new ProductName(null))
                .withMessage(VALIDATION_ERROR_PRODUCT_NAME_IS_NULL);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void shouldFailWhenValueIsBlank(String value) {
        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> new ProductName(value))
                .withMessage(VALIDATION_ERROR_PRODUCT_NAME_IS_BLANK);
    }
}
