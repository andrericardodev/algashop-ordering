package com.algashop.ordering.domain.valueobject.id;

import io.hypersistence.tsid.TSID;
import org.junit.jupiter.api.Test;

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
        TSID tsid = TSID.fast();
        OrderId orderId = new OrderId(tsid);

        assertThat(orderId)
                .isEqualTo(new OrderId(tsid))
                .hasToString(tsid.toString());
    }

    @Test
    void shouldFailWhenValueIsNull() {
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new OrderId(null))
                .withMessage(VALIDATION_ERROR_ID_IS_NULL);
    }
}
