package com.algashop.ordering.infrastructure.persistence.assembler;

import com.algashop.ordering.domain.model.entity.Order;
import com.algashop.ordering.domain.model.entity.OrderItem;
import com.algashop.ordering.domain.model.entity.OrderStatus;
import com.algashop.ordering.domain.model.valueobject.Quantity;
import com.algashop.ordering.infrastructure.persistence.entity.CustomerPersistenceEntity;
import com.algashop.ordering.infrastructure.persistence.entity.OrderItemPersistenceEntity;
import com.algashop.ordering.infrastructure.persistence.entity.OrderPersistenceEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;

import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.CUSTOMER_ID;
import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.completeDraft;
import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.existingOrder;
import static com.algashop.ordering.domain.model.valueobject.ProductTestDataBuilder.cheapProduct;
import static com.algashop.ordering.infrastructure.persistence.entity.CustomerPersistenceEntityTestDataBuilder.existingCustomer;
import static com.algashop.ordering.infrastructure.persistence.entity.OrderPersistenceEntityTestDataBuilder.validBilling;
import static com.algashop.ordering.infrastructure.persistence.entity.OrderPersistenceEntityTestDataBuilder.validShipping;
import static org.assertj.core.api.Assertions.assertThat;

class OrderPersistenceEntityAssemblerTest {

    private static final CustomerPersistenceEntity CUSTOMER = existingCustomer().id(CUSTOMER_ID.value()).build();

    @ParameterizedTest
    @EnumSource(OrderStatus.class)
    void shouldConvertFromDomain(OrderStatus status) {
        Order order = existingOrder(status).version(3L).build();

        OrderPersistenceEntity entity = OrderPersistenceEntityAssembler.fromDomain(order, CUSTOMER);

        assertThat(entity.getId()).isEqualTo(order.id().toLong());
        assertThat(entity.getVersion()).isEqualTo(3L);
        assertThat(entity.getCustomer()).isSameAs(CUSTOMER);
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
        OrderItem item = order.items().getFirst();
        assertThat(entity.getItems()).singleElement().satisfies(itemEntity -> {
            assertThat(itemEntity.getId()).isEqualTo(item.id().toLong());
            assertThat(itemEntity.getOrder()).isSameAs(entity);
            assertThat(itemEntity.getProductId()).isEqualTo(item.productId().value());
            assertThat(itemEntity.getProductName()).isEqualTo(item.productName().value());
            assertThat(itemEntity.getPrice()).isEqualTo(item.price().value());
            assertThat(itemEntity.getQuantity()).isEqualTo(item.quantity().value());
            assertThat(itemEntity.getTotalAmount()).isEqualTo(item.totalAmount().value());
        });
    }

    @Test
    void shouldConvertDraftWithoutOptionalFields() {
        OrderPersistenceEntity entity = OrderPersistenceEntityAssembler.fromDomain(Order.draft(CUSTOMER_ID), CUSTOMER);

        assertThat(entity.getPaymentMethod()).isNull();
        assertThat(entity.getBilling()).isNull();
        assertThat(entity.getShipping()).isNull();
    }

    @Test
    void shouldMergeIntoGivenEntity() {
        OrderPersistenceEntity entity = OrderPersistenceEntityAssembler.fromDomain(existingOrder(OrderStatus.PAID).build(), CUSTOMER);
        Order order = Order.draft(CUSTOMER_ID);

        OrderPersistenceEntity merged = OrderPersistenceEntityAssembler.merge(entity, order, CUSTOMER);

        assertThat(merged).isSameAs(entity);
        assertThat(merged).usingRecursiveComparison().isEqualTo(OrderPersistenceEntityAssembler.fromDomain(order, CUSTOMER));
        assertThat(merged.getStatus()).isEqualTo("DRAFT");
        assertThat(merged.getPaymentMethod()).isNull();
        assertThat(merged.getPlacedAt()).isNull();
        assertThat(merged.getPaidAt()).isNull();
        assertThat(merged.getBilling()).isNull();
        assertThat(merged.getShipping()).isNull();
        assertThat(merged.getItems()).isEmpty();
    }

    @Test
    void shouldReuseItemEntitiesWhenMerging() {
        Order order = completeDraft();
        OrderPersistenceEntity entity = OrderPersistenceEntityAssembler.fromDomain(order, CUSTOMER);
        List<OrderItemPersistenceEntity> itemsBefore = entity.getItems();
        OrderItemPersistenceEntity itemBefore = itemsBefore.getFirst();

        order.changeItemQuantity(order.items().getFirst().id(), new Quantity(5));
        order.addItem(cheapProduct().build(), new Quantity(1));
        OrderPersistenceEntityAssembler.merge(entity, order, CUSTOMER);

        assertThat(entity.getItems()).isSameAs(itemsBefore).hasSize(2)
                .allSatisfy(item -> assertThat(item.getOrder()).isSameAs(entity));
        assertThat(entity.getItems().getFirst()).isSameAs(itemBefore);
        assertThat(itemBefore.getQuantity()).isEqualTo(5);
    }

    @Test
    void shouldKeepOnlyRemainingItemEntityWhenMergingOrderWithRemovedItem() {
        Order order = completeDraft();
        order.addItem(cheapProduct().build(), new Quantity(1));
        OrderPersistenceEntity entity = OrderPersistenceEntityAssembler.fromDomain(order, CUSTOMER);
        assertThat(entity.getItems()).hasSize(2);
        OrderItemPersistenceEntity remaining = entity.getItems().getLast();

        order.removeItem(order.items().getFirst().id());
        OrderPersistenceEntityAssembler.merge(entity, order, CUSTOMER);

        assertThat(entity.getItems()).singleElement().isSameAs(remaining);
    }
}
