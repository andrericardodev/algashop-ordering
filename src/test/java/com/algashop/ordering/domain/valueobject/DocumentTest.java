package com.algashop.ordering.domain.valueobject;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static com.algashop.ordering.domain.exception.ErrorMessages.VALIDATION_ERROR_DOCUMENT_IS_BLANK;
import static com.algashop.ordering.domain.exception.ErrorMessages.VALIDATION_ERROR_DOCUMENT_IS_NULL;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class DocumentTest {

    @Test
    void shouldBeEqualWhenValuesAreEqual() {
        Document value = new Document("123-45-6789");

        assertThat(value)
                .isEqualTo(new Document("123-45-6789"))
                .hasToString("123-45-6789");
    }

    @Test
    void shouldTrimValue() {
        Document value = new Document("  123-45-6789 \t");

        assertThat(value.value()).isEqualTo("123-45-6789");
        assertThat(value).hasToString("123-45-6789");
    }

    @Test
    void shouldBeEqualWhenValuesDifferOnlyBySurroundingWhitespace() {
        assertThat(new Document(" 123-45-6789")).isEqualTo(new Document("123-45-6789 "));
    }

    @Test
    void shouldFailWhenValueIsNull() {
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new Document(null))
                .withMessage(VALIDATION_ERROR_DOCUMENT_IS_NULL);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "   \t"})
    void shouldFailWhenValueIsBlank(String value) {
        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> new Document(value))
                .withMessage(VALIDATION_ERROR_DOCUMENT_IS_BLANK);
    }
}
