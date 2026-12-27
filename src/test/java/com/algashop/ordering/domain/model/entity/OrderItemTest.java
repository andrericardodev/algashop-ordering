package com.algashop.ordering.domain.model.entity;

import com.algashop.ordering.domain.model.valueobject.Money;
import com.algashop.ordering.domain.model.valueobject.id.OrderItemId;
import com.algashop.ordering.domain.model.valueobject.Quantity;
import org.junit.jupiter.api.Test;

import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.*;
import static com.algashop.ordering.domain.model.exception.ErrorMessages.*;
import static com.algashop.ordering.domain.model.valueobject.ProductTestDataBuilder.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class OrderItemTest {

    @Test
    void shouldCreateBrandNewItemCalculatingTotal() {
        OrderItem item = brandNewItem().build();

        assertThat(item.id()).isNotNull();
        assertThat(item.orderId()).isEqualTo(ORDER_ID);
        assertThat(item.productId()).isEqualTo(PRODUCT_ID);
        assertThat(item.productName()).isEqualTo(PRODUCT_NAME);
        assertThat(item.price()).isEqualTo(PRICE);
        assertThat(item.quantity()).isEqualTo(QUANTITY);
        assertThat(item.totalAmount()).isEqualTo(new Money("201.00"));
    }

    @Test
    void shouldFailWhenOrderIdIsNull() {
        OrderItem.BrandNewOrderItemBuilder builder = brandNewItem().orderId(null);

        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(builder::build)
                .withMessage(VALIDATION_ERROR_ORDER_ID_IS_NULL);
    }

    @Test
    void shouldRecalculateTotalWhenQuantityChanges() {
        OrderItem item = brandNewItem().build();

        item.changeQuantity(new Quantity(3));

        assertThat(item.quantity()).isEqualTo(new Quantity(3));
        assertThat(item.totalAmount()).isEqualTo(new Money("301.50"));
    }

    @Test
    void shouldFailAndKeepStateWhenChangingToInvalidQuantity() {
        OrderItem item = brandNewItem().build();

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> item.changeQuantity(Quantity.ZERO))
                .withMessage(VALIDATION_ERROR_QUANTITY_MUST_BE_POSITIVE);
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> item.changeQuantity(null))
                .withMessage(VALIDATION_ERROR_QUANTITY_IS_NULL);
        assertThat(item.quantity()).isEqualTo(QUANTITY);
    }

    @Test
    void shouldCompareById() {
        OrderItemId id = new OrderItemId();
        OrderItem.ExistingOrderItemBuilder builder = OrderItem.existing().id(id).orderId(ORDER_ID)
                .productId(PRODUCT_ID).productName(PRODUCT_NAME).price(PRICE).quantity(QUANTITY)
                .totalAmount(new Money("201.00"));
        OrderItem item = builder.build();

        assertThat(item).isEqualTo(builder.price(Money.ZERO).build())
                .hasSameHashCodeAs(builder.build())
                .isNotEqualTo(brandNewItem().build())
                .isNotEqualTo(null);
    }
}
