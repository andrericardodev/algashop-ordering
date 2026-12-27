package com.algashop.ordering.domain.model.valueobject.id;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.VALIDATION_ERROR_ID_IS_NULL;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class ShoppingCartItemIdTest {

    @Test
    void shouldGenerateNewIdWhenNoValueIsGiven() {
        ShoppingCartItemId id = new ShoppingCartItemId();

        assertThat(id.value()).isNotNull();
        assertThat(id).isNotEqualTo(new ShoppingCartItemId());
    }

    @Test
    void shouldBeEqualWhenValuesAreEqual() {
        UUID uuid = UUID.randomUUID();
        ShoppingCartItemId id = new ShoppingCartItemId(uuid);

        assertThat(id)
                .isEqualTo(new ShoppingCartItemId(uuid))
                .hasToString(uuid.toString());
    }

    @Test
    void shouldFailWhenValueIsNull() {
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new ShoppingCartItemId(null))
                .withMessage(VALIDATION_ERROR_ID_IS_NULL);
    }
}
