package com.algashop.ordering.domain.model.valueobject.id;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.VALIDATION_ERROR_ID_IS_NULL;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class ProductIdTest {

    @Test
    void shouldGenerateNewIdWhenNoValueIsGiven() {
        ProductId productId = new ProductId();

        assertThat(productId.value()).isNotNull();
        assertThat(productId).isNotEqualTo(new ProductId());
    }

    @Test
    void shouldBeEqualWhenValuesAreEqual() {
        UUID uuid = UUID.randomUUID();
        ProductId productId = new ProductId(uuid);

        assertThat(productId)
                .isEqualTo(new ProductId(uuid))
                .hasToString(uuid.toString());
    }

    @Test
    void shouldFailWhenValueIsNull() {
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new ProductId(null))
                .withMessage(VALIDATION_ERROR_ID_IS_NULL);
    }
}
