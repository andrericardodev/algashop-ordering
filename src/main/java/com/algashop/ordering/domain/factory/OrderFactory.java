package com.algashop.ordering.domain.factory;

import com.algashop.ordering.domain.entity.Order;
import com.algashop.ordering.domain.entity.PaymentMethod;
import com.algashop.ordering.domain.valueobject.Billing;
import com.algashop.ordering.domain.valueobject.Product;
import com.algashop.ordering.domain.valueobject.Quantity;
import com.algashop.ordering.domain.valueobject.Shipping;
import com.algashop.ordering.domain.valueobject.id.CustomerId;

public final class OrderFactory {

    private OrderFactory() {
    }

    /** Draft with shipping, billing, payment method and a first item, ready to be placed. */
    public static Order filled(CustomerId customerId, Shipping shipping, Billing billing,
                               PaymentMethod paymentMethod, Product product, Quantity productQuantity) {
        Order order = Order.draft(customerId);
        order.changeShipping(shipping);
        order.changeBilling(billing);
        order.changePaymentMethod(paymentMethod);
        order.addItem(product, productQuantity);
        return order;
    }
}
