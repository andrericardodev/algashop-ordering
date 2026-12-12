package com.algashop.ordering.domain.exception;

import com.algashop.ordering.domain.valueobject.id.OrderId;

public class OrderCannotBePlacedException extends DomainException {

    public OrderCannotBePlacedException(String messageTemplate, OrderId id) {
        super(String.format(messageTemplate, id));
    }

}
