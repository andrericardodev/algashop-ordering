package com.algashop.ordering.domain.model.valueobject.id;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.VALIDATION_ERROR_ID_IS_NULL;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class ShoppingCartIdTest {

    @Test
    void shouldGenerateNewIdWhenNoValueIsGiven() {
        ShoppingCartId id = new ShoppingCartId();

        assertThat(id.value()).isNotNull();
        assertThat(id).isNotEqualTo(new ShoppingCartId());
    }

    @Test
    void shouldBeEqualWhenValuesAreEqual() {
        UUID uuid = UUID.randomUUID();
        ShoppingCartId id = new ShoppingCartId(uuid);

        assertThat(id)
                .isEqualTo(new ShoppingCartId(uuid))
                .hasToString(uuid.toString());
    }

    @Test
    void shouldFailWhenValueIsNull() {
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new ShoppingCartId(null))
                .withMessage(VALIDATION_ERROR_ID_IS_NULL);
    }
}
