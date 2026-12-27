package com.algashop.ordering.domain.model.exception;

import com.algashop.ordering.domain.model.valueobject.id.OrderId;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.ERROR_ORDER_WITH_EXPECTED_DELIVERY_DATE_IN_PAST;
import static com.algashop.ordering.domain.model.exception.ErrorMessages.ERROR_ORDER_WITHOUT_BILLING;
import static com.algashop.ordering.domain.model.exception.ErrorMessages.ERROR_ORDER_WITHOUT_ITEMS;
import static com.algashop.ordering.domain.model.exception.ErrorMessages.ERROR_ORDER_WITHOUT_PAYMENT_METHOD;
import static com.algashop.ordering.domain.model.exception.ErrorMessages.ERROR_ORDER_WITHOUT_SHIPPING;

public class OrderCannotBePlacedException extends DomainException {

    private OrderCannotBePlacedException(String messageTemplate, OrderId orderId) {
        super(String.format(messageTemplate, orderId));
    }

    public static OrderCannotBePlacedException withoutItems(OrderId orderId) {
        return new OrderCannotBePlacedException(ERROR_ORDER_WITHOUT_ITEMS, orderId);
    }

    public static OrderCannotBePlacedException withoutShipping(OrderId orderId) {
        return new OrderCannotBePlacedException(ERROR_ORDER_WITHOUT_SHIPPING, orderId);
    }

    public static OrderCannotBePlacedException withoutBilling(OrderId orderId) {
        return new OrderCannotBePlacedException(ERROR_ORDER_WITHOUT_BILLING, orderId);
    }

    public static OrderCannotBePlacedException withoutPaymentMethod(OrderId orderId) {
        return new OrderCannotBePlacedException(ERROR_ORDER_WITHOUT_PAYMENT_METHOD, orderId);
    }

    public static OrderCannotBePlacedException withExpectedDeliveryDateInPast(OrderId orderId) {
        return new OrderCannotBePlacedException(ERROR_ORDER_WITH_EXPECTED_DELIVERY_DATE_IN_PAST, orderId);
    }

}
