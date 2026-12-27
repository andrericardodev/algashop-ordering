package com.algashop.ordering.domain.model.entity;

import com.algashop.ordering.domain.model.exception.ShoppingCartItemIncompatibleProductException;
import com.algashop.ordering.domain.model.valueobject.Money;
import com.algashop.ordering.domain.model.valueobject.ProductName;
import com.algashop.ordering.domain.model.valueobject.Quantity;
import com.algashop.ordering.domain.model.valueobject.id.ShoppingCartItemId;
import org.junit.jupiter.api.Test;

import static com.algashop.ordering.domain.model.entity.ShoppingCartTestDataBuilder.*;
import static com.algashop.ordering.domain.model.exception.ErrorMessages.*;
import static com.algashop.ordering.domain.model.valueobject.ProductTestDataBuilder.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class ShoppingCartItemTest {

    @Test
    void shouldCreateBrandNewItemCalculatingTotal() {
        ShoppingCartItem item = brandNewCartItem().build();

        assertThat(item.id()).isNotNull();
        assertThat(item.shoppingCartId()).isEqualTo(SHOPPING_CART_ID);
        assertThat(item.productId()).isEqualTo(PRODUCT_ID);
        assertThat(item.productName()).isEqualTo(PRODUCT_NAME);
        assertThat(item.price()).isEqualTo(PRICE);
        assertThat(item.quantity()).isEqualTo(QUANTITY);
        assertThat(item.isAvailable()).isTrue();
        assertThat(item.totalAmount()).isEqualTo(ITEM_TOTAL_AMOUNT);
    }

    @Test
    void shouldFailWhenShoppingCartIdIsNull() {
        ShoppingCartItem.BrandNewShoppingCartItemBuilder builder = brandNewCartItem().shoppingCartId(null);

        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(builder::build)
                .withMessage(VALIDATION_ERROR_SHOPPING_CART_ID_IS_NULL);
    }

    @Test
    void shouldRecalculateTotalWhenQuantityChanges() {
        ShoppingCartItem item = brandNewCartItem().build();

        item.changeQuantity(new Quantity(3));

        assertThat(item.quantity()).isEqualTo(new Quantity(3));
        assertThat(item.totalAmount()).isEqualTo(new Money("301.50"));
    }

    @Test
    void shouldFailAndKeepStateWhenChangingQuantityToZero() {
        ShoppingCartItem item = brandNewCartItem().build();

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> item.changeQuantity(Quantity.ZERO))
                .withMessage(VALIDATION_ERROR_QUANTITY_MUST_BE_POSITIVE);
        assertThat(item.quantity()).isEqualTo(QUANTITY);
        assertThat(item.totalAmount()).isEqualTo(ITEM_TOTAL_AMOUNT);
    }

    @Test
    void shouldRefreshProductDataAndRecalculateTotal() {
        ShoppingCartItem item = brandNewCartItem().build();

        item.refresh(validProduct().name(new ProductName("Notebook Pro")).price(new Money("150.00"))
                .inStock(false).build());

        assertThat(item.productName()).isEqualTo(new ProductName("Notebook Pro"));
        assertThat(item.price()).isEqualTo(new Money("150.00"));
        assertThat(item.isAvailable()).isFalse();
        assertThat(item.totalAmount()).isEqualTo(new Money("300.00"));
    }

    @Test
    void shouldFailAndKeepStateWhenRefreshingWithIncompatibleProduct() {
        ShoppingCartItem item = brandNewCartItem().build();

        assertThatExceptionOfType(ShoppingCartItemIncompatibleProductException.class)
                .isThrownBy(() -> item.refresh(cheapProduct().build()))
                .withMessage(ERROR_SHOPPING_CART_ITEM_INCOMPATIBLE_PRODUCT, item.id(), CHEAP_PRODUCT_ID);
        assertThat(item.productName()).isEqualTo(PRODUCT_NAME);
        assertThat(item.price()).isEqualTo(PRICE);
    }

    @Test
    void shouldCompareById() {
        ShoppingCartItemId id = new ShoppingCartItemId();
        ShoppingCartItem.ExistingShoppingCartItemBuilder builder = ShoppingCartItem.existing().id(id)
                .shoppingCartId(SHOPPING_CART_ID).productId(PRODUCT_ID).productName(PRODUCT_NAME).price(PRICE)
                .quantity(QUANTITY).available(true).totalAmount(ITEM_TOTAL_AMOUNT);
        ShoppingCartItem item = builder.build();

        assertThat(item).isEqualTo(builder.price(Money.ZERO).build())
                .hasSameHashCodeAs(builder.build())
                .isNotEqualTo(brandNewCartItem().build())
                .isNotEqualTo(null);
    }
}
