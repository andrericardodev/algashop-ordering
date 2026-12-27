package com.algashop.ordering.domain.model.entity;

import com.algashop.ordering.domain.model.valueobject.id.CustomerId;
import com.algashop.ordering.domain.model.valueobject.id.OrderId;
import com.algashop.ordering.domain.model.valueobject.id.ShoppingCartId;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AggregateRootTest {

    @Test
    void customerShouldExposeItsIdAsAggregateRoot() {
        CustomerId id = new CustomerId();
        AggregateRoot<CustomerId> root = CustomerTestDataBuilder.existingCustomer().id(id).build();

        assertThat(root.id()).isEqualTo(id);
    }

    @Test
    void orderShouldExposeItsIdAsAggregateRoot() {
        AggregateRoot<OrderId> root = OrderTestDataBuilder.existingOrder().build();

        assertThat(root.id()).isEqualTo(OrderTestDataBuilder.ORDER_ID);
    }

    @Test
    void shoppingCartShouldExposeItsIdAsAggregateRoot() {
        ShoppingCart cart = ShoppingCartTestDataBuilder.cartWithItem();
        AggregateRoot<ShoppingCartId> root = cart;

        assertThat(root.id()).isNotNull().isEqualTo(cart.id());
    }

}
