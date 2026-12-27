package com.algashop.ordering.domain.model.entity;

import com.algashop.ordering.domain.model.valueobject.Billing;
import com.algashop.ordering.domain.model.valueobject.id.CustomerId;
import com.algashop.ordering.domain.model.valueobject.Document;
import com.algashop.ordering.domain.model.valueobject.Email;
import com.algashop.ordering.domain.model.valueobject.FullName;
import com.algashop.ordering.domain.model.valueobject.Money;
import com.algashop.ordering.domain.model.valueobject.id.OrderId;
import com.algashop.ordering.domain.model.valueobject.Phone;
import com.algashop.ordering.domain.model.valueobject.Quantity;
import com.algashop.ordering.domain.model.valueobject.Recipient;
import com.algashop.ordering.domain.model.valueobject.Shipping;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static com.algashop.ordering.domain.model.valueobject.AddressTestDataBuilder.validAddress;
import static com.algashop.ordering.domain.model.valueobject.ProductTestDataBuilder.PRICE;
import static com.algashop.ordering.domain.model.valueobject.ProductTestDataBuilder.PRODUCT_ID;
import static com.algashop.ordering.domain.model.valueobject.ProductTestDataBuilder.PRODUCT_NAME;
import static com.algashop.ordering.domain.model.valueobject.ProductTestDataBuilder.validProduct;

public final class OrderTestDataBuilder {

    public static final OrderId ORDER_ID = new OrderId();
    public static final CustomerId CUSTOMER_ID = new CustomerId();
    public static final Quantity QUANTITY = new Quantity(2);
    public static final Money SHIPPING_COST = new Money("15.00");
    /** Total of one item with a valid product and {@link #QUANTITY}, plus {@link #SHIPPING_COST}. */
    public static final Money TOTAL_AMOUNT = new Money("216.00");
    public static final LocalDate PAST_DELIVERY_DATE = LocalDate.of(2025, 1, 15);
    public static final OffsetDateTime PLACED_AT = OffsetDateTime.of(2025, 1, 10, 12, 0, 0, 0, ZoneOffset.UTC);
    public static final OffsetDateTime PAID_AT = PLACED_AT.plusHours(1);
    public static final OffsetDateTime READY_AT = PLACED_AT.plusDays(1);
    public static final OffsetDateTime CANCELED_AT = PLACED_AT.plusDays(2);
    public static final Recipient RECIPIENT =
            new Recipient(new FullName("John", "Doe"), new Document("255-08-0578"), new Phone("478-256-2504"));
    /** Shipping of a restored order, whose delivery date has already passed. */
    public static final Shipping PAST_SHIPPING =
            new Shipping(RECIPIENT, validAddress().build(), SHIPPING_COST, PAST_DELIVERY_DATE);
    public static final Billing BILLING =
            new Billing(new Recipient(new FullName("Jane", "Doe"), new Document("255-08-0579"),
                    new Phone("478-256-2505")), new Email("jane.doe@email.com"), validAddress().build());
    public static final Recipient OTHER_RECIPIENT =
            new Recipient(new FullName("Mary", "Smith"), new Document("255-08-0580"), new Phone("478-256-2506"));
    public static final Billing OTHER_BILLING =
            new Billing(OTHER_RECIPIENT, new Email("mary.smith@email.com"), validAddress().number("999").build());

    private OrderTestDataBuilder() {
    }

    /** Current date in UTC, the same reference used by {@link Order}. */
    public static LocalDate today() {
        return LocalDate.now(ZoneOffset.UTC);
    }

    public static LocalDate tomorrow() {
        return today().plusDays(1);
    }

    /** Shipping to be delivered tomorrow. */
    public static Shipping.ShippingBuilder validShipping() {
        return PAST_SHIPPING.toBuilder().expectedDeliveryDate(tomorrow());
    }

    public static OrderItem.BrandNewOrderItemBuilder brandNewItem() {
        return OrderItem.brandNew().orderId(ORDER_ID).productId(PRODUCT_ID).productName(PRODUCT_NAME).price(PRICE)
                .quantity(QUANTITY);
    }

    /** Draft with one item, shipping, billing and payment method, ready to be placed. */
    public static Order completeDraft() {
        Order order = Order.draft(CUSTOMER_ID);
        order.addItem(validProduct().build(), QUANTITY);
        order.changeShipping(validShipping().build());
        order.changeBilling(BILLING);
        order.changePaymentMethod(PaymentMethod.CREDIT_CARD);
        return order;
    }

    public static Order.ExistingOrderBuilder existingOrder() {
        return existingOrder(OrderStatus.DRAFT);
    }

    /** Fills the dates an order in the given status would have. A canceled order was canceled after being placed. */
    public static Order.ExistingOrderBuilder existingOrder(OrderStatus status) {
        Order.ExistingOrderBuilder builder = Order.existing()
                .id(ORDER_ID)
                .customerId(CUSTOMER_ID)
                .totalAmount(TOTAL_AMOUNT)
                .totalItems(QUANTITY)
                .shipping(PAST_SHIPPING)
                .billing(BILLING)
                .paymentMethod(PaymentMethod.CREDIT_CARD)
                .status(status)
                .items(List.of(brandNewItem().build()));
        return switch (status) {
            case DRAFT -> builder;
            case PLACED -> builder.placedAt(PLACED_AT);
            case PAID -> builder.placedAt(PLACED_AT).paidAt(PAID_AT);
            case READY -> builder.placedAt(PLACED_AT).paidAt(PAID_AT).readyAt(READY_AT);
            case CANCELED -> builder.placedAt(PLACED_AT).canceledAt(CANCELED_AT);
        };
    }
}
