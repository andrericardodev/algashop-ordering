package com.algashop.ordering.domain.valueobject;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static com.algashop.ordering.domain.exception.ErrorMessages.VALIDATION_ERROR_ID_IS_NULL;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class OrderIdTest {

    @Test
    void shouldGenerateNewIdWhenNoValueIsGiven() {
        OrderId orderId = new OrderId();

        assertThat(orderId.value()).isNotNull();
        assertThat(orderId).isNotEqualTo(new OrderId());
    }

    @Test
    void shouldBeEqualWhenValuesAreEqual() {
        UUID uuid = UUID.randomUUID();
        OrderId orderId = new OrderId(uuid);

        assertThat(orderId)
                .isEqualTo(new OrderId(uuid))
                .hasToString(uuid.toString());
    }

    @Test
    void shouldFailWhenValueIsNull() {
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new OrderId(null))
                .withMessage(VALIDATION_ERROR_ID_IS_NULL);
    }
}
