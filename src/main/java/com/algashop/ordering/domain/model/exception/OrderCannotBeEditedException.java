package com.algashop.ordering.domain.model.exception;

import com.algashop.ordering.domain.model.entity.OrderStatus;
import com.algashop.ordering.domain.model.valueobject.id.OrderId;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.ERROR_ORDER_CANNOT_BE_EDITED;

public class OrderCannotBeEditedException extends DomainException {

    public OrderCannotBeEditedException(OrderId orderId, OrderStatus status) {
        super(String.format(ERROR_ORDER_CANNOT_BE_EDITED, orderId, status));
    }

}
