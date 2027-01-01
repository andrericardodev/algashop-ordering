package com.algashop.ordering.infrastructure.persistence.assembler;

import com.algashop.ordering.domain.model.entity.Order;
import com.algashop.ordering.domain.model.entity.OrderStatus;
import com.algashop.ordering.infrastructure.persistence.entity.OrderPersistenceEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.CUSTOMER_ID;
import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.existingOrder;
import static com.algashop.ordering.infrastructure.persistence.entity.OrderPersistenceEntityTestDataBuilder.validBilling;
import static com.algashop.ordering.infrastructure.persistence.entity.OrderPersistenceEntityTestDataBuilder.validShipping;
import static org.assertj.core.api.Assertions.assertThat;

class OrderPersistenceEntityAssemblerTest {

    @ParameterizedTest
    @EnumSource(OrderStatus.class)
    void shouldConvertFromDomain(OrderStatus status) {
        Order order = existingOrder(status).build();

        OrderPersistenceEntity entity = OrderPersistenceEntityAssembler.fromDomain(order);

        assertThat(entity.getId()).isEqualTo(order.id().toLong());
        assertThat(entity.getCustomerId()).isEqualTo(order.customerId().value());
        assertThat(entity.getTotalAmount()).isEqualTo(order.totalAmount().value());
        assertThat(entity.getTotalItems()).isEqualTo(order.totalItems().value());
        assertThat(entity.getStatus()).isEqualTo(status.name());
        assertThat(entity.getPaymentMethod()).isEqualTo(order.paymentMethod().name());
        assertThat(entity.getPlacedAt()).isEqualTo(order.placedAt());
        assertThat(entity.getPaidAt()).isEqualTo(order.paidAt());
        assertThat(entity.getReadyAt()).isEqualTo(order.readyAt());
        assertThat(entity.getCanceledAt()).isEqualTo(order.canceledAt());
        assertThat(entity.getBilling()).isEqualTo(validBilling());
        assertThat(entity.getShipping()).isEqualTo(validShipping());
    }

    @Test
    void shouldConvertDraftWithoutOptionalFields() {
        OrderPersistenceEntity entity = OrderPersistenceEntityAssembler.fromDomain(Order.draft(CUSTOMER_ID));

        assertThat(entity.getPaymentMethod()).isNull();
        assertThat(entity.getBilling()).isNull();
        assertThat(entity.getShipping()).isNull();
    }

    @Test
    void shouldMergeIntoGivenEntity() {
        OrderPersistenceEntity entity = OrderPersistenceEntityAssembler.fromDomain(existingOrder(OrderStatus.PAID).build());
        Order order = Order.draft(CUSTOMER_ID);

        OrderPersistenceEntity merged = OrderPersistenceEntityAssembler.merge(entity, order);

        assertThat(merged).isSameAs(entity);
        assertThat(merged).usingRecursiveComparison().isEqualTo(OrderPersistenceEntityAssembler.fromDomain(order));
        assertThat(merged.getStatus()).isEqualTo("DRAFT");
        assertThat(merged.getPaymentMethod()).isNull();
        assertThat(merged.getPlacedAt()).isNull();
        assertThat(merged.getPaidAt()).isNull();
        assertThat(merged.getBilling()).isNull();
        assertThat(merged.getShipping()).isNull();
    }
}
