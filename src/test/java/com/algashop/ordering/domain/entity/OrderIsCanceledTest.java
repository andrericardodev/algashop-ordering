package com.algashop.ordering.domain.entity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static com.algashop.ordering.domain.entity.OrderTestDataBuilder.existingOrder;
import static org.assertj.core.api.Assertions.assertThat;

class OrderIsCanceledTest {

    @Test
    void shouldBeCanceledWhenStatusIsCanceled() {
        Order order = existingOrder(OrderStatus.CANCELED).build();

        assertThat(order.isCanceled()).isTrue();
    }

    @ParameterizedTest
    @EnumSource(value = OrderStatus.class, mode = EnumSource.Mode.EXCLUDE, names = "CANCELED")
    void shouldNotBeCanceledWhenStatusIsNotCanceled(OrderStatus status) {
        Order order = existingOrder(status).build();

        assertThat(order.isCanceled()).isFalse();
    }

    @Test
    void shouldBecomeCanceledAfterCancel() {
        Order order = existingOrder(OrderStatus.PAID).build();
        assertThat(order.isCanceled()).isFalse();

        order.cancel();

        assertThat(order.isCanceled()).isTrue();
    }

}
