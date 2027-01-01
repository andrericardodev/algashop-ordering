package com.algashop.ordering.infrastructure.persistence.disassembler;

import com.algashop.ordering.domain.model.entity.Order;
import com.algashop.ordering.domain.model.entity.OrderStatus;
import com.algashop.ordering.domain.model.entity.PaymentMethod;
import com.algashop.ordering.infrastructure.persistence.entity.OrderPersistenceEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.CANCELED_AT;
import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.CUSTOMER_ID;
import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.ORDER_ID;
import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.PAID_AT;
import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.PLACED_AT;
import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.QUANTITY;
import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.READY_AT;
import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.TOTAL_AMOUNT;
import static com.algashop.ordering.infrastructure.persistence.entity.OrderPersistenceEntityTestDataBuilder.existingOrder;
import static org.assertj.core.api.Assertions.assertThat;

class OrderPersistenceEntityDisassemblerTest {

    @ParameterizedTest
    @EnumSource(OrderStatus.class)
    void shouldConvertToDomain(OrderStatus status) {
        OrderPersistenceEntity entity = existingOrder()
                .status(status.name())
                .placedAt(PLACED_AT)
                .paidAt(PAID_AT)
                .readyAt(READY_AT)
                .canceledAt(CANCELED_AT)
                .build();

        Order order = OrderPersistenceEntityDisassembler.toDomain(entity);

        assertThat(order.id()).isEqualTo(ORDER_ID);
        assertThat(order.customerId()).isEqualTo(CUSTOMER_ID);
        assertThat(order.totalAmount()).isEqualTo(TOTAL_AMOUNT);
        assertThat(order.totalItems()).isEqualTo(QUANTITY);
        assertThat(order.status()).isEqualTo(status);
        assertThat(order.paymentMethod()).isEqualTo(PaymentMethod.CREDIT_CARD);
        assertThat(order.placedAt()).isEqualTo(PLACED_AT);
        assertThat(order.paidAt()).isEqualTo(PAID_AT);
        assertThat(order.readyAt()).isEqualTo(READY_AT);
        assertThat(order.canceledAt()).isEqualTo(CANCELED_AT);
    }

    @Test
    void shouldConvertDraftWithoutOptionalFields() {
        Order order = OrderPersistenceEntityDisassembler.toDomain(existingOrder().paymentMethod(null).build());

        assertThat(order.isDraft()).isTrue();
        assertThat(order.paymentMethod()).isNull();
        assertThat(order.placedAt()).isNull();
        assertThat(order.paidAt()).isNull();
        assertThat(order.readyAt()).isNull();
        assertThat(order.canceledAt()).isNull();
    }
}
