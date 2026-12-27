package com.algashop.ordering.domain.model.entity;

import com.algashop.ordering.domain.model.exception.OrderCannotBeEditedException;
import com.algashop.ordering.domain.model.exception.OrderDoesNotContainOrderItemException;
import com.algashop.ordering.domain.model.valueobject.Money;
import com.algashop.ordering.domain.model.valueobject.Quantity;
import com.algashop.ordering.domain.model.valueobject.id.OrderItemId;
import org.junit.jupiter.api.Test;

import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.*;
import static com.algashop.ordering.domain.model.exception.ErrorMessages.*;
import static com.algashop.ordering.domain.model.valueobject.ProductTestDataBuilder.cheapProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class OrderRemoveItemTest {

    @Test
    void shouldRemoveOnlyGivenItemAndRecalculateTotals() {
        Order order = completeDraft();
        order.addItem(cheapProduct().build(), new Quantity(3));
        OrderItem first = order.items().get(0);
        OrderItem second = order.items().get(1);

        order.removeItem(first.id());

        assertThat(order.items()).containsExactly(second);
        assertThat(order.totalItems()).isEqualTo(new Quantity(3));
        assertThat(order.totalAmount()).isEqualTo(new Money("45.00"));
    }

    @Test
    void shouldKeepOnlyShippingCostWhenLastItemIsRemoved() {
        Order order = completeDraft();

        order.removeItem(order.items().get(0).id());

        assertThat(order.items()).isEmpty();
        assertThat(order.totalItems()).isEqualTo(Quantity.ZERO);
        assertThat(order.totalAmount()).isEqualTo(SHIPPING_COST);
    }

    @Test
    void shouldNotRemoveItemThatIsNotInOrder() {
        Order order = completeDraft();
        OrderItemId unknownId = new OrderItemId();

        assertThatExceptionOfType(OrderDoesNotContainOrderItemException.class)
                .isThrownBy(() -> order.removeItem(unknownId))
                .withMessage(ERROR_ORDER_DOES_NOT_CONTAIN_ORDER_ITEM, order.id(), unknownId);
        assertThat(order.items()).hasSize(1);
        assertThat(order.totalAmount()).isEqualTo(TOTAL_AMOUNT);
    }

    @Test
    void shouldNotRemoveItemFromPlacedOrder() {
        Order order = existingOrder(OrderStatus.PLACED).build();
        OrderItemId itemId = order.items().get(0).id();

        assertThatExceptionOfType(OrderCannotBeEditedException.class)
                .isThrownBy(() -> order.removeItem(itemId))
                .withMessage(ERROR_ORDER_CANNOT_BE_EDITED, order.id(), OrderStatus.PLACED);
        assertThat(order.items()).hasSize(1);
    }

    @Test
    void shouldRejectNullItemIdBeforeCheckingIfOrderIsChangeable() {
        Order order = existingOrder(OrderStatus.PLACED).build();

        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> order.removeItem(null))
                .withMessage(VALIDATION_ERROR_ID_IS_NULL);
    }

}
