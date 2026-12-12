package com.algashop.ordering.domain.exception;

import com.algashop.ordering.domain.entity.OrderStatus;
import com.algashop.ordering.domain.valueobject.id.OrderId;

import static com.algashop.ordering.domain.exception.ErrorMessages.ERROR_ORDER_NOT_EDITABLE;

public class OrderNotEditableException extends DomainException {

    public OrderNotEditableException(OrderId orderId, OrderStatus status) {
        super(String.format(ERROR_ORDER_NOT_EDITABLE, orderId, status));
    }

}
