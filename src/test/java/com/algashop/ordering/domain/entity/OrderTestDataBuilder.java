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
    public static final ShippingInfo SHIPPING =
            new ShippingInfo(new FullName("John", "Doe"), new Document("255-08-0578"), new Phone("478-256-2504"),
                    validAddress().build());
    public static final BillingInfo BILLING =
            new BillingInfo(new FullName("Jane", "Doe"), new Document("255-08-0579"), new Phone("478-256-2505"),
                    validAddress().build());

    private OrderTestDataBuilder() {
    }

    public static OrderItem.BrandNewOrderItemBuilder brandNewItem() {
        return OrderItem.brandNew().orderId(ORDER_ID).productId(PRODUCT_ID).productName(PRODUCT_NAME).price(PRICE)
                .quantity(QUANTITY);
    }

    /** Draft with one item, shipping, billing and payment method, ready to be placed. */
    public static Order completeDraft() {
        Order order = Order.draft(CUSTOMER_ID);
        order.addItem(PRODUCT, QUANTITY);
        order.changeShipping(SHIPPING, SHIPPING_COST, LocalDate.now().plusDays(5));
        order.changeBilling(BILLING);
        order.changePaymentMethod(PaymentMethod.CREDIT_CARD);
        return order;
    }

    public static Order.ExistingOrderBuilder existingOrder() {
        return Order.existing()
                .id(ORDER_ID)
                .customerId(CUSTOMER_ID)
                .totalAmount(new Money("216.00"))
                .shippingCost(SHIPPING_COST)
                .totalItems(QUANTITY)
                .expectedDeliveryDate(LocalDate.of(2025, 1, 15))
                .shipping(SHIPPING)
                .billing(BILLING)
                .paymentMethod(PaymentMethod.CREDIT_CARD)
                .status(OrderStatus.DRAFT)
                .items(List.of(brandNewItem().build()));
    }
}
