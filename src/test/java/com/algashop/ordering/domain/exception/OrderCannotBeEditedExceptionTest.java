package com.algashop.ordering.domain.exception;

import com.algashop.ordering.domain.entity.OrderStatus;
import com.algashop.ordering.domain.valueobject.id.OrderId;
import org.junit.jupiter.api.Test;

import static com.algashop.ordering.domain.exception.ErrorMessages.ERROR_ORDER_CANNOT_BE_EDITED;
import static org.assertj.core.api.Assertions.assertThat;

class OrderCannotBeEditedExceptionTest {

    @Test
    void shouldDescribeOrderAndItsStatus() {
        OrderId orderId = new OrderId();

        assertThat(new OrderCannotBeEditedException(orderId, OrderStatus.PLACED))
                .isInstanceOf(DomainException.class)
                .hasMessage(ERROR_ORDER_CANNOT_BE_EDITED, orderId, OrderStatus.PLACED)
                .hasNoCause();
    }

}
