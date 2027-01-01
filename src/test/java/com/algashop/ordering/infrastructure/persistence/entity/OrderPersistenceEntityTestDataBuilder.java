package com.algashop.ordering.infrastructure.persistence.entity;

import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.CUSTOMER_ID;
import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.ORDER_ID;
import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.QUANTITY;
import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.TOTAL_AMOUNT;

public final class OrderPersistenceEntityTestDataBuilder {

    private OrderPersistenceEntityTestDataBuilder() {
    }

    /** Draft with payment method and no dates, with the same values as the order of the domain's test data builder. */
    public static OrderPersistenceEntity.OrderPersistenceEntityBuilder existingOrder() {
        return OrderPersistenceEntity.builder()
                .id(ORDER_ID.toLong())
                .customerId(CUSTOMER_ID.value())
                .totalAmount(TOTAL_AMOUNT.value())
                .totalItems(QUANTITY.value())
                .status("DRAFT")
                .paymentMethod("CREDIT_CARD");
    }
}
