package com.algashop.ordering.domain.valueobject;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static com.algashop.ordering.domain.exception.ErrorMessages.VALIDATION_ERROR_ID_IS_NULL;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class OrderItemIdTest {

    @Test
    void shouldGenerateNewIdWhenNoValueIsGiven() {
        OrderItemId orderItemId = new OrderItemId();

        assertThat(orderItemId.value()).isNotNull();
        assertThat(orderItemId).isNotEqualTo(new OrderItemId());
    }

    @Test
    void shouldBeEqualWhenValuesAreEqual() {
        UUID uuid = UUID.randomUUID();
        OrderItemId orderItemId = new OrderItemId(uuid);

        assertThat(orderItemId)
                .isEqualTo(new OrderItemId(uuid))
                .hasToString(uuid.toString());
    }

    @Test
    void shouldFailWhenValueIsNull() {
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new OrderItemId(null))
                .withMessage(VALIDATION_ERROR_ID_IS_NULL);
    }
}
