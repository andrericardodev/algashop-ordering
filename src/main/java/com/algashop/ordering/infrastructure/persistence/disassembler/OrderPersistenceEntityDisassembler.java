package com.algashop.ordering.infrastructure.persistence.disassembler;

import com.algashop.ordering.domain.model.entity.Order;
import com.algashop.ordering.domain.model.entity.OrderItem;
import com.algashop.ordering.domain.model.entity.OrderStatus;
import com.algashop.ordering.domain.model.entity.PaymentMethod;
import com.algashop.ordering.domain.model.valueobject.Address;
import com.algashop.ordering.domain.model.valueobject.Billing;
import com.algashop.ordering.domain.model.valueobject.Document;
import com.algashop.ordering.domain.model.valueobject.Email;
import com.algashop.ordering.domain.model.valueobject.FullName;
import com.algashop.ordering.domain.model.valueobject.Money;
import com.algashop.ordering.domain.model.valueobject.Phone;
import com.algashop.ordering.domain.model.valueobject.ProductName;
import com.algashop.ordering.domain.model.valueobject.Quantity;
import com.algashop.ordering.domain.model.valueobject.Recipient;
import com.algashop.ordering.domain.model.valueobject.Shipping;
import com.algashop.ordering.domain.model.valueobject.ZipCode;
import com.algashop.ordering.domain.model.valueobject.id.CustomerId;
import com.algashop.ordering.domain.model.valueobject.id.OrderId;
import com.algashop.ordering.domain.model.valueobject.id.OrderItemId;
import com.algashop.ordering.domain.model.valueobject.id.ProductId;
import com.algashop.ordering.infrastructure.persistence.embeddable.AddressEmbeddable;
import com.algashop.ordering.infrastructure.persistence.embeddable.BillingEmbeddable;
import com.algashop.ordering.infrastructure.persistence.embeddable.RecipientEmbeddable;
import com.algashop.ordering.infrastructure.persistence.embeddable.ShippingEmbeddable;
import com.algashop.ordering.infrastructure.persistence.entity.OrderItemPersistenceEntity;
import com.algashop.ordering.infrastructure.persistence.entity.OrderPersistenceEntity;

public final class OrderPersistenceEntityDisassembler {

    private OrderPersistenceEntityDisassembler() {}

    public static Order toDomain(OrderPersistenceEntity entity) {
        return Order.existing()
                .id(new OrderId(entity.getId()))
                .version(entity.getVersion())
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
                .billing(toDomain(entity.getBilling()))
                .shipping(toDomain(entity.getShipping()))
                .items(entity.getItems().stream().map(OrderPersistenceEntityDisassembler::toDomain).toList())
                .build();
    }

    private static OrderItem toDomain(OrderItemPersistenceEntity item) {
        return OrderItem.existing()
                .id(new OrderItemId(item.getId()))
                .orderId(new OrderId(item.getOrder().getId()))
                .productId(new ProductId(item.getProductId()))
                .productName(new ProductName(item.getProductName()))
                .price(new Money(item.getPrice()))
                .quantity(new Quantity(item.getQuantity()))
                .totalAmount(new Money(item.getTotalAmount()))
                .build();
    }

    private static Billing toDomain(BillingEmbeddable billing) {
        if (billing == null) {
            return null;
        }
        return Billing.builder()
                .recipient(toDomain(billing.getRecipient()))
                .email(new Email(billing.getEmail()))
                .address(toDomain(billing.getAddress()))
                .build();
    }

    private static Shipping toDomain(ShippingEmbeddable shipping) {
        if (shipping == null) {
            return null;
        }
        return Shipping.builder()
                .recipient(toDomain(shipping.getRecipient()))
                .address(toDomain(shipping.getAddress()))
                .cost(new Money(shipping.getCost()))
                .expectedDeliveryDate(shipping.getExpectedDeliveryDate())
                .build();
    }

    /** Hibernate loads an embeddable as null when all its columns are null. Billing and Shipping reject it. */
    private static Recipient toDomain(RecipientEmbeddable recipient) {
        if (recipient == null) {
            return null;
        }
        return Recipient.builder()
                .fullName(new FullName(recipient.getFirstName(), recipient.getLastName()))
                .document(new Document(recipient.getDocument()))
                .phone(new Phone(recipient.getPhone()))
                .build();
    }

    /** Hibernate loads an embeddable as null when all its columns are null. Billing and Shipping reject it. */
    private static Address toDomain(AddressEmbeddable address) {
        if (address == null) {
            return null;
        }
        return Address.builder()
                .street(address.getStreet())
                .number(address.getNumber())
                .complement(address.getComplement())
                .neighborhood(address.getNeighborhood())
                .city(address.getCity())
                .state(address.getState())
                .zipCode(new ZipCode(address.getZipCode()))
                .build();
    }
}
