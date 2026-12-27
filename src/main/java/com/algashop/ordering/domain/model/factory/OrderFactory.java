package com.algashop.ordering.domain.model.factory;

import com.algashop.ordering.domain.model.entity.Order;
import com.algashop.ordering.domain.model.entity.PaymentMethod;
import com.algashop.ordering.domain.model.valueobject.Billing;
import com.algashop.ordering.domain.model.valueobject.Product;
import com.algashop.ordering.domain.model.valueobject.Quantity;
import com.algashop.ordering.domain.model.valueobject.Shipping;
import com.algashop.ordering.domain.model.valueobject.id.CustomerId;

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
