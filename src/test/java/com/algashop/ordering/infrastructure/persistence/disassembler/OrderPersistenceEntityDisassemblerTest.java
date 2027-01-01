package com.algashop.ordering.infrastructure.persistence.disassembler;

import com.algashop.ordering.domain.model.entity.Order;
import com.algashop.ordering.domain.model.entity.OrderStatus;
import com.algashop.ordering.domain.model.entity.PaymentMethod;
import com.algashop.ordering.domain.model.valueobject.Money;
import com.algashop.ordering.domain.model.valueobject.id.OrderItemId;
import com.algashop.ordering.infrastructure.persistence.embeddable.BillingEmbeddable;
import com.algashop.ordering.infrastructure.persistence.embeddable.ShippingEmbeddable;
import com.algashop.ordering.infrastructure.persistence.entity.OrderItemPersistenceEntity;
import com.algashop.ordering.infrastructure.persistence.entity.OrderPersistenceEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;

import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.BILLING;
import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.CANCELED_AT;
import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.CUSTOMER_ID;
import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.ORDER_ID;
import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.PAID_AT;
import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.PAST_SHIPPING;
import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.PLACED_AT;
import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.QUANTITY;
import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.READY_AT;
import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.TOTAL_AMOUNT;
import static com.algashop.ordering.domain.model.exception.ErrorMessages.VALIDATION_ERROR_ADDRESS_IS_NULL;
import static com.algashop.ordering.domain.model.exception.ErrorMessages.VALIDATION_ERROR_RECIPIENT_IS_NULL;
import static com.algashop.ordering.domain.model.valueobject.ProductTestDataBuilder.PRICE;
import static com.algashop.ordering.domain.model.valueobject.ProductTestDataBuilder.PRODUCT_ID;
import static com.algashop.ordering.domain.model.valueobject.ProductTestDataBuilder.PRODUCT_NAME;
import static com.algashop.ordering.infrastructure.persistence.entity.OrderPersistenceEntityTestDataBuilder.existingItem;
import static com.algashop.ordering.infrastructure.persistence.entity.OrderPersistenceEntityTestDataBuilder.existingOrder;
import static com.algashop.ordering.infrastructure.persistence.entity.OrderPersistenceEntityTestDataBuilder.validBilling;
import static com.algashop.ordering.infrastructure.persistence.entity.OrderPersistenceEntityTestDataBuilder.validShipping;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class OrderPersistenceEntityDisassemblerTest {

    @ParameterizedTest
    @EnumSource(OrderStatus.class)
    void shouldConvertToDomain(OrderStatus status) {
        OrderPersistenceEntity entity = existingOrder()
                .version(3L)
                .status(status.name())
                .placedAt(PLACED_AT)
                .paidAt(PAID_AT)
                .readyAt(READY_AT)
                .canceledAt(CANCELED_AT)
                .build();

        Order order = OrderPersistenceEntityDisassembler.toDomain(entity);

        assertThat(order.id()).isEqualTo(ORDER_ID);
        assertThat(order.version()).isEqualTo(3L);
        assertThat(order.customerId()).isEqualTo(CUSTOMER_ID);
        assertThat(order.totalAmount()).isEqualTo(TOTAL_AMOUNT);
        assertThat(order.totalItems()).isEqualTo(QUANTITY);
        assertThat(order.status()).isEqualTo(status);
        assertThat(order.paymentMethod()).isEqualTo(PaymentMethod.CREDIT_CARD);
        assertThat(order.placedAt()).isEqualTo(PLACED_AT);
        assertThat(order.paidAt()).isEqualTo(PAID_AT);
        assertThat(order.readyAt()).isEqualTo(READY_AT);
        assertThat(order.canceledAt()).isEqualTo(CANCELED_AT);
        assertThat(order.billing()).isEqualTo(BILLING);
        assertThat(order.shipping()).isEqualTo(PAST_SHIPPING);
    }

    @Test
    void shouldConvertDraftWithoutOptionalFields() {
        Order order = OrderPersistenceEntityDisassembler.toDomain(
                existingOrder().paymentMethod(null).billing(null).shipping(null).build());

        assertThat(order.isDraft()).isTrue();
        assertThat(order.paymentMethod()).isNull();
        assertThat(order.placedAt()).isNull();
        assertThat(order.paidAt()).isNull();
        assertThat(order.readyAt()).isNull();
        assertThat(order.canceledAt()).isNull();
        assertThat(order.billing()).isNull();
        assertThat(order.shipping()).isNull();
    }

    @Test
    void shouldConvertItems() {
        OrderPersistenceEntity entity = existingOrder().build();
        OrderItemPersistenceEntity itemEntity = existingItem().build();
        entity.replaceItems(List.of(itemEntity));

        Order order = OrderPersistenceEntityDisassembler.toDomain(entity);

        assertThat(order.items()).singleElement().satisfies(item -> {
            assertThat(item.id()).isEqualTo(new OrderItemId(itemEntity.getId()));
            assertThat(item.orderId()).isEqualTo(ORDER_ID);
            assertThat(item.productId()).isEqualTo(PRODUCT_ID);
            assertThat(item.productName()).isEqualTo(PRODUCT_NAME);
            assertThat(item.price()).isEqualTo(PRICE);
            assertThat(item.quantity()).isEqualTo(QUANTITY);
            assertThat(item.totalAmount()).isEqualTo(new Money("201.00"));
        });
    }

    @Test
    void shouldRejectBillingWithoutRecipient() {
        BillingEmbeddable billing = validBilling();
        billing.setRecipient(null);
        OrderPersistenceEntity entity = existingOrder().billing(billing).build();

        assertThatNullPointerException()
                .isThrownBy(() -> OrderPersistenceEntityDisassembler.toDomain(entity))
                .withMessage(VALIDATION_ERROR_RECIPIENT_IS_NULL);
    }

    @Test
    void shouldRejectBillingWithoutAddress() {
        BillingEmbeddable billing = validBilling();
        billing.setAddress(null);
        OrderPersistenceEntity entity = existingOrder().billing(billing).build();

        assertThatNullPointerException()
                .isThrownBy(() -> OrderPersistenceEntityDisassembler.toDomain(entity))
                .withMessage(VALIDATION_ERROR_ADDRESS_IS_NULL);
    }

    @Test
    void shouldRejectShippingWithoutRecipient() {
        ShippingEmbeddable shipping = validShipping();
        shipping.setRecipient(null);
        OrderPersistenceEntity entity = existingOrder().shipping(shipping).build();

        assertThatNullPointerException()
                .isThrownBy(() -> OrderPersistenceEntityDisassembler.toDomain(entity))
                .withMessage(VALIDATION_ERROR_RECIPIENT_IS_NULL);
    }

    @Test
    void shouldRejectShippingWithoutAddress() {
        ShippingEmbeddable shipping = validShipping();
        shipping.setAddress(null);
        OrderPersistenceEntity entity = existingOrder().shipping(shipping).build();

        assertThatNullPointerException()
                .isThrownBy(() -> OrderPersistenceEntityDisassembler.toDomain(entity))
                .withMessage(VALIDATION_ERROR_ADDRESS_IS_NULL);
    }
}
