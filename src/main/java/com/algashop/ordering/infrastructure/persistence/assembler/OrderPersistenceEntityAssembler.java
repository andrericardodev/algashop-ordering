package com.algashop.ordering.infrastructure.persistence.assembler;

import com.algashop.ordering.domain.model.entity.Order;
import com.algashop.ordering.infrastructure.persistence.entity.OrderPersistenceEntity;

public final class OrderPersistenceEntityAssembler {

    private OrderPersistenceEntityAssembler() {}

    public static OrderPersistenceEntity fromDomain(Order order) {
        return merge(new OrderPersistenceEntity(), order);
    }

    /** Overwrites the state of the given entity with the order's and returns that same entity. */
    // TODO: map items, shipping and billing once OrderPersistenceEntity supports them
    public static OrderPersistenceEntity merge(OrderPersistenceEntity entity, Order order) {
        entity.setId(order.id().toLong());
        entity.setCustomerId(order.customerId().value());
        entity.setTotalAmount(order.totalAmount().value());
        entity.setTotalItems(order.totalItems().value());
        entity.setStatus(order.status().name());
        entity.setPaymentMethod(order.paymentMethod() == null ? null : order.paymentMethod().name());
        entity.setPlacedAt(order.placedAt());
        entity.setPaidAt(order.paidAt());
        entity.setCanceledAt(order.canceledAt());
        entity.setReadyAt(order.readyAt());
        return entity;
    }
}
