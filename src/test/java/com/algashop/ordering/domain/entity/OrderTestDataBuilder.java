package com.algashop.ordering.domain.entity;

import com.algashop.ordering.domain.valueobject.BillingInfo;
import com.algashop.ordering.domain.valueobject.id.CustomerId;
import com.algashop.ordering.domain.valueobject.Document;
import com.algashop.ordering.domain.valueobject.FullName;
import com.algashop.ordering.domain.valueobject.Money;
import com.algashop.ordering.domain.valueobject.id.OrderId;
import com.algashop.ordering.domain.valueobject.Phone;
import com.algashop.ordering.domain.valueobject.Product;
import com.algashop.ordering.domain.valueobject.id.ProductId;
import com.algashop.ordering.domain.valueobject.ProductName;
import com.algashop.ordering.domain.valueobject.Quantity;
import com.algashop.ordering.domain.valueobject.ShippingInfo;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static com.algashop.ordering.domain.valueobject.AddressTestDataBuilder.validAddress;

public final class OrderTestDataBuilder {

    public static final OrderId ORDER_ID = new OrderId();
    public static final CustomerId CUSTOMER_ID = new CustomerId();
    public static final ProductId PRODUCT_ID = new ProductId();
    public static final ProductName PRODUCT_NAME = new ProductName("Notebook");
    public static final Money PRICE = new Money("100.50");
    public static final Product PRODUCT = new Product(PRODUCT_ID, PRODUCT_NAME, PRICE, true);
    public static final Product CHEAP_PRODUCT =
            new Product(new ProductId(), new ProductName("Mouse"), new Money("10.00"), true);
    public static final Quantity QUANTITY = new Quantity(2);
    public static final Money SHIPPING_COST = new Money("15.00");
    /** Total of one item with {@link #PRODUCT} and {@link #QUANTITY}, plus {@link #SHIPPING_COST}. */
    public static final Money TOTAL_AMOUNT = new Money("216.00");
    public static final LocalDate PAST_DELIVERY_DATE = LocalDate.of(2025, 1, 15);
    public static final OffsetDateTime PLACED_AT = OffsetDateTime.of(2025, 1, 10, 12, 0, 0, 0, ZoneOffset.UTC);
    public static final OffsetDateTime PAID_AT = PLACED_AT.plusHours(1);
    public static final OffsetDateTime READY_AT = PLACED_AT.plusDays(1);
    public static final OffsetDateTime CANCELED_AT = PLACED_AT.plusDays(2);
    public static final ShippingInfo SHIPPING =
            new ShippingInfo(new FullName("John", "Doe"), new Document("255-08-0578"), new Phone("478-256-2504"),
                    validAddress().build());
    public static final BillingInfo BILLING =
            new BillingInfo(new FullName("Jane", "Doe"), new Document("255-08-0579"), new Phone("478-256-2505"),
                    validAddress().build());
    public static final ShippingInfo OTHER_SHIPPING =
            new ShippingInfo(new FullName("Mary", "Smith"), new Document("255-08-0580"), new Phone("478-256-2506"),
                    validAddress().number("999").build());
    public static final BillingInfo OTHER_BILLING =
            new BillingInfo(new FullName("Mary", "Smith"), new Document("255-08-0580"), new Phone("478-256-2506"),
                    validAddress().number("999").build());

    private OrderTestDataBuilder() {
    }

    /** Current date in UTC, the same reference used by {@link Order}. */
    public static LocalDate today() {
        return LocalDate.now(ZoneOffset.UTC);
    }

    public static LocalDate tomorrow() {
        return today().plusDays(1);
    }

    public static OrderItem.BrandNewOrderItemBuilder brandNewItem() {
        return OrderItem.brandNew().orderId(ORDER_ID).productId(PRODUCT_ID).productName(PRODUCT_NAME).price(PRICE)
                .quantity(QUANTITY);
    }

    /** Draft with one item, shipping, billing and payment method, ready to be placed. */
    public static Order completeDraft() {
        Order order = Order.draft(CUSTOMER_ID);
        order.addItem(PRODUCT, QUANTITY);
        order.changeShipping(SHIPPING, SHIPPING_COST, tomorrow());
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
                .shippingCost(SHIPPING_COST)
                .totalItems(QUANTITY)
                .expectedDeliveryDate(PAST_DELIVERY_DATE)
                .shipping(SHIPPING)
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
