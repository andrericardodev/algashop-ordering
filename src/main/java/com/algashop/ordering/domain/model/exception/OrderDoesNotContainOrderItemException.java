package com.algashop.ordering.domain.model.exception;

import com.algashop.ordering.domain.model.valueobject.id.OrderId;
import com.algashop.ordering.domain.model.valueobject.id.OrderItemId;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.ERROR_ORDER_DOES_NOT_CONTAIN_ORDER_ITEM;

public class OrderDoesNotContainOrderItemException extends DomainException {

    public OrderDoesNotContainOrderItemException(OrderId orderId, OrderItemId orderItemId) {
        super(String.format(ERROR_ORDER_DOES_NOT_CONTAIN_ORDER_ITEM, orderId, orderItemId));
    }

}
