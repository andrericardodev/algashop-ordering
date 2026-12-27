package com.algashop.ordering.domain.model.exception;

import com.algashop.ordering.domain.model.valueobject.id.OrderId;
import com.algashop.ordering.domain.model.valueobject.id.OrderItemId;
import org.junit.jupiter.api.Test;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.ERROR_ORDER_DOES_NOT_CONTAIN_ORDER_ITEM;
import static org.assertj.core.api.Assertions.assertThat;

class OrderDoesNotContainOrderItemExceptionTest {

    @Test
    void shouldDescribeOrderAndMissingItem() {
        OrderId orderId = new OrderId();
        OrderItemId orderItemId = new OrderItemId();

        assertThat(new OrderDoesNotContainOrderItemException(orderId, orderItemId))
                .isInstanceOf(DomainException.class)
                .hasMessage(ERROR_ORDER_DOES_NOT_CONTAIN_ORDER_ITEM, orderId, orderItemId)
                .hasNoCause();
    }

}
