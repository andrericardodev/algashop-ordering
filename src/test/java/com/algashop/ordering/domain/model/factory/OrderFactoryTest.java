package com.algashop.ordering.domain.model.factory;

import com.algashop.ordering.domain.model.entity.Order;
import com.algashop.ordering.domain.model.entity.PaymentMethod;
import com.algashop.ordering.domain.model.exception.ProductOutOfStockException;
import com.algashop.ordering.domain.model.valueobject.Shipping;
import org.junit.jupiter.api.Test;

import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.*;
import static com.algashop.ordering.domain.model.exception.ErrorMessages.*;
import static com.algashop.ordering.domain.model.valueobject.ProductTestDataBuilder.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class OrderFactoryTest {

    @Test
    void shouldCreateFilledDraft() {
        Shipping shipping = validShipping().build();

        Order order = OrderFactory.filled(CUSTOMER_ID, shipping, BILLING, PaymentMethod.CREDIT_CARD,
                validProduct().build(), QUANTITY);

        assertThat(order.id()).isNotNull();
        assertThat(order.customerId()).isEqualTo(CUSTOMER_ID);
        assertThat(order.isDraft()).isTrue();
        assertThat(order.shipping()).isEqualTo(shipping);
        assertThat(order.billing()).isEqualTo(BILLING);
        assertThat(order.paymentMethod()).isEqualTo(PaymentMethod.CREDIT_CARD);
        assertThat(order.items()).singleElement().satisfies(item -> {
            assertThat(item.orderId()).isEqualTo(order.id());
            assertThat(item.productId()).isEqualTo(PRODUCT_ID);
            assertThat(item.productName()).isEqualTo(PRODUCT_NAME);
            assertThat(item.price()).isEqualTo(PRICE);
            assertThat(item.quantity()).isEqualTo(QUANTITY);
        });
        assertThat(order.totalItems()).isEqualTo(QUANTITY);
        assertThat(order.totalAmount()).isEqualTo(TOTAL_AMOUNT);
    }

    @Test
    void shouldCreateDraftThatCanBePlaced() {
        Order order = OrderFactory.filled(CUSTOMER_ID, validShipping().build(), BILLING,
                PaymentMethod.GATEWAY_BALANCE, validProduct().build(), QUANTITY);

        order.place();

        assertThat(order.isPlaced()).isTrue();
    }

    @Test
    void shouldNotCreateWithOutOfStockProduct() {
        assertThatExceptionOfType(ProductOutOfStockException.class)
                .isThrownBy(() -> OrderFactory.filled(CUSTOMER_ID, validShipping().build(), BILLING,
                        PaymentMethod.CREDIT_CARD, outOfStockProduct().build(), QUANTITY));
    }

    @Test
    void shouldNotCreateWithPastDeliveryDate() {
        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> OrderFactory.filled(CUSTOMER_ID, PAST_SHIPPING, BILLING,
                        PaymentMethod.CREDIT_CARD, validProduct().build(), QUANTITY))
                .withMessage(VALIDATION_ERROR_EXPECTED_DELIVERY_DATE_IN_PAST);
    }

    @Test
    void shouldNotCreateWithNullCustomerId() {
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> OrderFactory.filled(null, validShipping().build(), BILLING,
                        PaymentMethod.CREDIT_CARD, validProduct().build(), QUANTITY))
                .withMessage(VALIDATION_ERROR_CUSTOMER_ID_IS_NULL);
    }

    @Test
    void shouldNotCreateWithNullShipping() {
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> OrderFactory.filled(CUSTOMER_ID, null, BILLING,
                        PaymentMethod.CREDIT_CARD, validProduct().build(), QUANTITY))
                .withMessage(VALIDATION_ERROR_SHIPPING_IS_NULL);
    }

    @Test
    void shouldNotCreateWithNullBilling() {
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> OrderFactory.filled(CUSTOMER_ID, validShipping().build(), null,
                        PaymentMethod.CREDIT_CARD, validProduct().build(), QUANTITY))
                .withMessage(VALIDATION_ERROR_BILLING_IS_NULL);
    }

    @Test
    void shouldNotCreateWithNullPaymentMethod() {
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> OrderFactory.filled(CUSTOMER_ID, validShipping().build(), BILLING,
                        null, validProduct().build(), QUANTITY))
                .withMessage(VALIDATION_ERROR_PAYMENT_METHOD_IS_NULL);
    }

    @Test
    void shouldNotCreateWithNullProduct() {
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> OrderFactory.filled(CUSTOMER_ID, validShipping().build(), BILLING,
                        PaymentMethod.CREDIT_CARD, null, QUANTITY))
                .withMessage(VALIDATION_ERROR_PRODUCT_IS_NULL);
    }

    @Test
    void shouldNotCreateWithNullProductQuantity() {
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> OrderFactory.filled(CUSTOMER_ID, validShipping().build(), BILLING,
                        PaymentMethod.CREDIT_CARD, validProduct().build(), null))
                .withMessage(VALIDATION_ERROR_QUANTITY_IS_NULL);
    }
}
