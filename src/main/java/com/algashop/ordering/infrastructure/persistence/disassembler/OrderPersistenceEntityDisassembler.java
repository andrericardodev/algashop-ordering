package com.algashop.ordering.infrastructure.persistence.disassembler;

import com.algashop.ordering.domain.model.entity.Order;
import com.algashop.ordering.domain.model.entity.OrderStatus;
import com.algashop.ordering.domain.model.entity.PaymentMethod;
import com.algashop.ordering.domain.model.valueobject.Money;
import com.algashop.ordering.domain.model.valueobject.Quantity;
import com.algashop.ordering.domain.model.valueobject.id.CustomerId;
import com.algashop.ordering.domain.model.valueobject.id.OrderId;
import com.algashop.ordering.infrastructure.persistence.entity.OrderPersistenceEntity;

import java.util.List;

public final class OrderPersistenceEntityDisassembler {

    private OrderPersistenceEntityDisassembler() {}

    // TODO: map items, shipping and billing once OrderPersistenceEntity supports them
    public static Order toDomain(OrderPersistenceEntity entity) {
        return Order.existing()
                .id(new OrderId(entity.getId()))
                .customerId(new CustomerId(entity.getCustomerId()))
                .totalAmount(new Money(entity.getTotalAmount()))
                .totalItems(new Quantity(entity.getTotalItems()))
                .status(OrderStatus.valueOf(entity.getStatus()))
                .paymentMethod(entity.getPaymentMethod() == null ? null
                        : PaymentMethod.valueOf(entity.getPaymentMethod()))
                .placedAt(entity.getPlacedAt())
                .paidAt(entity.getPaidAt())
                .canceledAt(entity.getCanceledAt())
                .readyAt(entity.getReadyAt())
                .items(List.of())
                .build();
    }
}
