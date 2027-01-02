package com.algashop.ordering.infrastructure.persistence.assembler;

import com.algashop.ordering.domain.model.entity.Order;
import com.algashop.ordering.domain.model.entity.OrderItem;
import com.algashop.ordering.domain.model.valueobject.Address;
import com.algashop.ordering.domain.model.valueobject.Billing;
import com.algashop.ordering.domain.model.valueobject.Recipient;
import com.algashop.ordering.domain.model.valueobject.Shipping;
import com.algashop.ordering.infrastructure.persistence.embeddable.AddressEmbeddable;
import com.algashop.ordering.infrastructure.persistence.embeddable.BillingEmbeddable;
import com.algashop.ordering.infrastructure.persistence.embeddable.RecipientEmbeddable;
import com.algashop.ordering.infrastructure.persistence.embeddable.ShippingEmbeddable;
import com.algashop.ordering.infrastructure.persistence.entity.CustomerPersistenceEntity;
import com.algashop.ordering.infrastructure.persistence.entity.OrderItemPersistenceEntity;
import com.algashop.ordering.infrastructure.persistence.entity.OrderPersistenceEntity;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class OrderPersistenceEntityAssembler {

    private OrderPersistenceEntityAssembler() {}

    public static OrderPersistenceEntity fromDomain(Order order, CustomerPersistenceEntity customer) {
        return merge(new OrderPersistenceEntity(), order, customer);
    }

    /**
     * Overwrites the state of the given entity with the order's and returns that same entity. The order only knows its
     * customer's id, so the caller provides the customer's entity, which can be just a reference.
     */
    public static OrderPersistenceEntity merge(OrderPersistenceEntity entity, Order order,
                                               CustomerPersistenceEntity customer) {
        entity.setId(order.id().toLong());
        entity.setVersion(order.version());
        entity.setCustomer(customer);
        entity.setTotalAmount(order.totalAmount().value());
        entity.setTotalItems(order.totalItems().value());
        entity.setStatus(order.status().name());
        entity.setPaymentMethod(order.paymentMethod() == null ? null : order.paymentMethod().name());
        entity.setPlacedAt(order.placedAt());
        entity.setPaidAt(order.paidAt());
        entity.setCanceledAt(order.canceledAt());
        entity.setReadyAt(order.readyAt());
        entity.setBilling(toEmbeddable(order.billing()));
        entity.setShipping(toEmbeddable(order.shipping()));
        entity.replaceItems(mergeItems(entity.getItems(), order.items()));
        return entity;
    }

    /** Reuses the entities of the items already stored, so they are updated instead of inserted again. */
    private static List<OrderItemPersistenceEntity> mergeItems(List<OrderItemPersistenceEntity> entities,
                                                               List<OrderItem> items) {
        Map<Long, OrderItemPersistenceEntity> entitiesById = entities.stream()
                .collect(Collectors.toMap(OrderItemPersistenceEntity::getId, Function.identity()));
        return items.stream()
                .map(item -> merge(
                        entitiesById.getOrDefault(item.id().toLong(), new OrderItemPersistenceEntity()), item))
                .toList();
    }

    private static OrderItemPersistenceEntity merge(OrderItemPersistenceEntity entity, OrderItem item) {
        entity.setId(item.id().toLong());
        entity.setProductId(item.productId().value());
        entity.setProductName(item.productName().value());
        entity.setPrice(item.price().value());
        entity.setQuantity(item.quantity().value());
        entity.setTotalAmount(item.totalAmount().value());
        return entity;
    }

    private static BillingEmbeddable toEmbeddable(Billing billing) {
        if (billing == null) {
            return null;
        }
        return BillingEmbeddable.builder()
                .recipient(toEmbeddable(billing.recipient()))
                .email(billing.email().value())
                .address(toEmbeddable(billing.address()))
                .build();
    }

    private static ShippingEmbeddable toEmbeddable(Shipping shipping) {
        if (shipping == null) {
            return null;
        }
        return ShippingEmbeddable.builder()
                .recipient(toEmbeddable(shipping.recipient()))
                .address(toEmbeddable(shipping.address()))
                .cost(shipping.cost().value())
                .expectedDeliveryDate(shipping.expectedDeliveryDate())
                .build();
    }

    private static RecipientEmbeddable toEmbeddable(Recipient recipient) {
        return RecipientEmbeddable.builder()
                .firstName(recipient.fullName().firstName())
                .lastName(recipient.fullName().lastName())
                .document(recipient.document().value())
                .phone(recipient.phone().value())
                .build();
    }

    private static AddressEmbeddable toEmbeddable(Address address) {
        return AddressEmbeddable.builder()
                .street(address.street())
                .number(address.number())
                .complement(address.complement())
                .neighborhood(address.neighborhood())
                .city(address.city())
                .state(address.state())
                .zipCode(address.zipCode().value())
                .build();
    }
}
