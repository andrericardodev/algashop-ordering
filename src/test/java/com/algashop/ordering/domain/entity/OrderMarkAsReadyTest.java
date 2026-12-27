package com.algashop.ordering.domain.entity;

import com.algashop.ordering.domain.exception.OrderStatusCannotBeChangedException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static com.algashop.ordering.domain.entity.OrderTestDataBuilder.existingOrder;
import static com.algashop.ordering.domain.exception.ErrorMessages.ERROR_ORDER_STATUS_CANNOT_BE_CHANGED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class OrderMarkAsReadyTest {

    @Test
    void shouldMarkPaidOrderAsReadyRecordingReadyAt() {
        Order order = existingOrder(OrderStatus.PAID).build();
        assertThat(order.isPaid()).isTrue();
        assertThat(order.readyAt()).isNull();
        OffsetDateTime before = OffsetDateTime.now(ZoneOffset.UTC);

        order.markAsReady();

        assertThat(order.isReady()).isTrue();
        assertThat(order.readyAt()).isBetween(before, OffsetDateTime.now(ZoneOffset.UTC));
    }

    @ParameterizedTest
    @EnumSource(value = OrderStatus.class, mode = EnumSource.Mode.EXCLUDE, names = "PAID")
    void shouldNotMarkAsReadyOrderThatIsNotPaid(OrderStatus status) {
        Order order = existingOrder(status).build();
        assertThat(order.status()).isEqualTo(status);
        OffsetDateTime readyAtBefore = order.readyAt();

        assertThatExceptionOfType(OrderStatusCannotBeChangedException.class)
                .isThrownBy(order::markAsReady)
                .withMessage(ERROR_ORDER_STATUS_CANNOT_BE_CHANGED, order.id(), status, OrderStatus.READY);
        assertThat(order.status()).isEqualTo(status);
        assertThat(order.readyAt()).isEqualTo(readyAtBefore);
    }

    @Test
    void shouldKeepReadyAtNullWhenOrderIsNotPaid() {
        Order order = existingOrder(OrderStatus.PLACED).build();

        assertThatExceptionOfType(OrderStatusCannotBeChangedException.class).isThrownBy(order::markAsReady);
        assertThat(order.readyAt()).isNull();
    }

}
