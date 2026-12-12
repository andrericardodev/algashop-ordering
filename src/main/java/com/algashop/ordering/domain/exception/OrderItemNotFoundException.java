package com.algashop.ordering.domain.exception;

import com.algashop.ordering.domain.valueobject.id.OrderId;
import com.algashop.ordering.domain.valueobject.id.OrderItemId;

import static com.algashop.ordering.domain.exception.ErrorMessages.ERROR_ORDER_ITEM_NOT_FOUND;

public class OrderItemNotFoundException extends DomainException {

    public OrderItemNotFoundException(OrderId orderId, OrderItemId orderItemId) {
        super(String.format(ERROR_ORDER_ITEM_NOT_FOUND, orderId, orderItemId));
    }

}
