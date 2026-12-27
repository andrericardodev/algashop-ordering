package com.algashop.ordering.domain.model.exception;

import com.algashop.ordering.domain.model.entity.OrderStatus;
import com.algashop.ordering.domain.model.valueobject.id.OrderId;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.ERROR_ORDER_STATUS_CANNOT_BE_CHANGED;

public class OrderStatusCannotBeChangedException extends DomainException {

    public OrderStatusCannotBeChangedException(OrderId orderId, OrderStatus currentStatus, OrderStatus newStatus) {
        super(String.format(ERROR_ORDER_STATUS_CANNOT_BE_CHANGED, orderId, currentStatus, newStatus));
    }

}
