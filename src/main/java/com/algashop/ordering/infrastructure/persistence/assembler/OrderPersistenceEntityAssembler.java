package com.algashop.ordering.infrastructure.persistence.assembler;

import com.algashop.ordering.domain.model.entity.Order;
import com.algashop.ordering.domain.model.valueobject.Address;
import com.algashop.ordering.domain.model.valueobject.Billing;
import com.algashop.ordering.domain.model.valueobject.Recipient;
import com.algashop.ordering.domain.model.valueobject.Shipping;
import com.algashop.ordering.infrastructure.persistence.embeddable.AddressEmbeddable;
import com.algashop.ordering.infrastructure.persistence.embeddable.BillingEmbeddable;
import com.algashop.ordering.infrastructure.persistence.embeddable.RecipientEmbeddable;
import com.algashop.ordering.infrastructure.persistence.embeddable.ShippingEmbeddable;
import com.algashop.ordering.infrastructure.persistence.entity.OrderPersistenceEntity;

public final class OrderPersistenceEntityAssembler {

    private OrderPersistenceEntityAssembler() {}

    public static OrderPersistenceEntity fromDomain(Order order) {
        return merge(new OrderPersistenceEntity(), order);
    }

    /** Overwrites the state of the given entity with the order's and returns that same entity. */
    // TODO: map items once OrderPersistenceEntity supports them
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
        entity.setBilling(toEmbeddable(order.billing()));
        entity.setShipping(toEmbeddable(order.shipping()));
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
