package com.algashop.ordering.infrastructure.persistence.provider;

import com.algashop.ordering.domain.model.entity.Order;
import com.algashop.ordering.domain.model.entity.OrderStatus;
import com.algashop.ordering.domain.model.entity.PaymentMethod;
import com.algashop.ordering.domain.model.repository.Orders;
import com.algashop.ordering.domain.model.valueobject.Money;
import com.algashop.ordering.domain.model.valueobject.Quantity;
import com.algashop.ordering.domain.model.valueobject.id.CustomerId;
import com.algashop.ordering.domain.model.valueobject.id.OrderId;
import com.algashop.ordering.infrastructure.persistence.entity.OrderPersistenceEntity;
import com.algashop.ordering.infrastructure.persistence.repository.OrderPersistenceEntityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class OrdersPersistenceProvider implements Orders {

    private final OrderPersistenceEntityRepository persistenceRepository;

    @Override
    public Optional<Order> ofId(OrderId orderId) {
        return persistenceRepository.findById(orderId.toLong()).map(OrdersPersistenceProvider::toDomain);
    }

    @Override
    public boolean exists(OrderId orderId) {
        return persistenceRepository.existsById(orderId.toLong());
    }

    @Override
    public void add(Order aggregateRoot) {
        persistenceRepository.save(toPersistence(aggregateRoot));
    }

    @Override
    public long count() {
        return persistenceRepository.count();
    }

    // TODO: map items, shipping and billing once OrderPersistenceEntity supports them
    private static OrderPersistenceEntity toPersistence(Order order) {
        return OrderPersistenceEntity.builder()
                .id(order.id().toLong())
                .customerId(order.customerId().value())
                .totalAmount(order.totalAmount().value())
                .totalItems(order.totalItems().value())
                .status(order.status().name())
                .paymentMethod(order.paymentMethod() == null ? null : order.paymentMethod().name())
                .placedAt(order.placedAt())
                .paidAt(order.paidAt())
                .canceledAt(order.canceledAt())
                .readyAt(order.readyAt())
                .build();
    }

    private static Order toDomain(OrderPersistenceEntity entity) {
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
