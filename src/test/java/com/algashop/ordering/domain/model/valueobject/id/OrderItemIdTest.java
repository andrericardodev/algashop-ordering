package com.algashop.ordering.domain.model.valueobject.id;

import io.hypersistence.tsid.TSID;
import org.junit.jupiter.api.Test;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.VALIDATION_ERROR_ID_IS_NULL;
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
        TSID tsid = TSID.fast();
        OrderItemId orderItemId = new OrderItemId(tsid);

        assertThat(orderItemId)
                .isEqualTo(new OrderItemId(tsid))
                .hasToString(tsid.toString());
    }

    @Test
    void shouldFailWhenValueIsNull() {
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new OrderItemId((TSID) null))
                .withMessage(VALIDATION_ERROR_ID_IS_NULL);
    }

    @Test
    void shouldConvertFromAndToLong() {
        OrderItemId orderItemId = new OrderItemId();

        assertThat(new OrderItemId(orderItemId.toLong())).isEqualTo(orderItemId);
    }

    @Test
    void shouldConvertFromAndToString() {
        OrderItemId orderItemId = new OrderItemId();

        assertThat(new OrderItemId(orderItemId.toString())).isEqualTo(orderItemId);
    }

    @Test
    void shouldFailWhenStringIsNull() {
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new OrderItemId((String) null))
                .withMessage(VALIDATION_ERROR_ID_IS_NULL);
    }

    @Test
    void shouldFailWhenStringIsNotAValidTsid() {
        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> new OrderItemId("invalid"));
    }
}
