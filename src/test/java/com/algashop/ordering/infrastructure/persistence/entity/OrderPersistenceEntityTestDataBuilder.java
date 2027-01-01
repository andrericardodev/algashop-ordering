package com.algashop.ordering.infrastructure.persistence.entity;

import com.algashop.ordering.infrastructure.persistence.embeddable.AddressEmbeddable;
import com.algashop.ordering.infrastructure.persistence.embeddable.BillingEmbeddable;
import com.algashop.ordering.infrastructure.persistence.embeddable.RecipientEmbeddable;
import com.algashop.ordering.infrastructure.persistence.embeddable.ShippingEmbeddable;

import java.math.BigDecimal;
import java.time.LocalDate;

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
                .paymentMethod("CREDIT_CARD")
                .billing(validBilling())
                .shipping(validShipping());
    }

    public static BillingEmbeddable validBilling() {
        return new BillingEmbeddable(new RecipientEmbeddable("Jane", "Doe", "255-08-0579", "478-256-2505"),
                "jane.doe@email.com", validAddress());
    }

    public static ShippingEmbeddable validShipping() {
        return new ShippingEmbeddable(new RecipientEmbeddable("John", "Doe", "255-08-0578", "478-256-2504"),
                validAddress(), new BigDecimal("15.00"), LocalDate.of(2025, 1, 15));
    }

    private static AddressEmbeddable validAddress() {
        return new AddressEmbeddable("Bourbon Street", "1134", "Apt. 114", "North Ville", "York",
                "South California", "12345");
    }
}
