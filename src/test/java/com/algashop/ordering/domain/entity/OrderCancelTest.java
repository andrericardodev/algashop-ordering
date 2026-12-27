package com.algashop.ordering.domain.entity;

import com.algashop.ordering.domain.exception.OrderStatusCannotBeChangedException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static com.algashop.ordering.domain.entity.OrderTestDataBuilder.CANCELED_AT;
import static com.algashop.ordering.domain.entity.OrderTestDataBuilder.existingOrder;
import static com.algashop.ordering.domain.exception.ErrorMessages.ERROR_ORDER_STATUS_CANNOT_BE_CHANGED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class OrderCancelTest {

    @ParameterizedTest
    @EnumSource(value = OrderStatus.class, mode = EnumSource.Mode.EXCLUDE, names = "CANCELED")
    void shouldCancelOrderRecordingCanceledAt(OrderStatus status) {
        Order order = existingOrder(status).build();
        assertThat(order.status()).isEqualTo(status);
        assertThat(order.canceledAt()).isNull();
        OffsetDateTime before = OffsetDateTime.now(ZoneOffset.UTC);

        order.cancel();

        assertThat(order.status()).isEqualTo(OrderStatus.CANCELED);
        assertThat(order.canceledAt()).isBetween(before, OffsetDateTime.now(ZoneOffset.UTC));
    }

    @Test
    void shouldCancelBrandNewDraft() {
        Order order = Order.draft(OrderTestDataBuilder.CUSTOMER_ID);

        order.cancel();

        assertThat(order.isCanceled()).isTrue();
        assertThat(order.canceledAt()).isNotNull();
    }

    @Test
    void shouldNotCancelOrderAlreadyCanceled() {
        Order order = existingOrder(OrderStatus.CANCELED).build();
        assertThat(order.canceledAt()).isEqualTo(CANCELED_AT);

        assertThatExceptionOfType(OrderStatusCannotBeChangedException.class)
                .isThrownBy(order::cancel)
                .withMessage(ERROR_ORDER_STATUS_CANNOT_BE_CHANGED, order.id(), OrderStatus.CANCELED,
                        OrderStatus.CANCELED);
        assertThat(order.status()).isEqualTo(OrderStatus.CANCELED);
        assertThat(order.canceledAt()).isEqualTo(CANCELED_AT);
    }

}
