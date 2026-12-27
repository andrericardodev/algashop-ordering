package com.algashop.ordering.domain.model.exception;

import com.algashop.ordering.domain.model.valueobject.id.OrderId;
import org.junit.jupiter.api.Test;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.ERROR_ORDER_WITH_EXPECTED_DELIVERY_DATE_IN_PAST;
import static com.algashop.ordering.domain.model.exception.ErrorMessages.ERROR_ORDER_WITHOUT_BILLING;
import static com.algashop.ordering.domain.model.exception.ErrorMessages.ERROR_ORDER_WITHOUT_ITEMS;
import static com.algashop.ordering.domain.model.exception.ErrorMessages.ERROR_ORDER_WITHOUT_PAYMENT_METHOD;
import static com.algashop.ordering.domain.model.exception.ErrorMessages.ERROR_ORDER_WITHOUT_SHIPPING;
import static org.assertj.core.api.Assertions.assertThat;

class OrderCannotBePlacedExceptionTest {

    private static final OrderId ORDER_ID = new OrderId();

    @Test
    void shouldDescribeOrderWithoutItems() {
        assertThat(OrderCannotBePlacedException.withoutItems(ORDER_ID))
                .isInstanceOf(DomainException.class)
                .hasMessage(ERROR_ORDER_WITHOUT_ITEMS, ORDER_ID);
    }

    @Test
    void shouldDescribeOrderWithoutShipping() {
        assertThat(OrderCannotBePlacedException.withoutShipping(ORDER_ID))
                .isInstanceOf(DomainException.class)
                .hasMessage(ERROR_ORDER_WITHOUT_SHIPPING, ORDER_ID);
    }

    @Test
    void shouldDescribeOrderWithoutBilling() {
        assertThat(OrderCannotBePlacedException.withoutBilling(ORDER_ID))
                .isInstanceOf(DomainException.class)
                .hasMessage(ERROR_ORDER_WITHOUT_BILLING, ORDER_ID);
    }

    @Test
    void shouldDescribeOrderWithoutPaymentMethod() {
        assertThat(OrderCannotBePlacedException.withoutPaymentMethod(ORDER_ID))
                .isInstanceOf(DomainException.class)
                .hasMessage(ERROR_ORDER_WITHOUT_PAYMENT_METHOD, ORDER_ID);
    }

    @Test
    void shouldDescribeOrderWithExpectedDeliveryDateInPast() {
        assertThat(OrderCannotBePlacedException.withExpectedDeliveryDateInPast(ORDER_ID))
                .isInstanceOf(DomainException.class)
                .hasMessage(ERROR_ORDER_WITH_EXPECTED_DELIVERY_DATE_IN_PAST, ORDER_ID);
    }

}
