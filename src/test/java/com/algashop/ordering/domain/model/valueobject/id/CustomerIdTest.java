package com.algashop.ordering.domain.model.valueobject.id;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.VALIDATION_ERROR_ID_IS_NULL;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class CustomerIdTest {

    @Test
    void shouldGenerateNewIdWhenNoValueIsGiven() {
        CustomerId customerId = new CustomerId();

        assertThat(customerId.value()).isNotNull();
        assertThat(customerId).isNotEqualTo(new CustomerId());
    }

    @Test
    void shouldBeEqualWhenValuesAreEqual() {
        UUID uuid = UUID.randomUUID();
        CustomerId customerId = new CustomerId(uuid);

        assertThat(customerId)
                .isEqualTo(new CustomerId(uuid))
                .hasToString(uuid.toString());
    }

    @Test
    void shouldFailWhenValueIsNull() {
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new CustomerId(null))
                .withMessage(VALIDATION_ERROR_ID_IS_NULL);
    }
}
