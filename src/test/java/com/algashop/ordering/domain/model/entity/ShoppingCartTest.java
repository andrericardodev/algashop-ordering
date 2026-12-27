package com.algashop.ordering.domain.model.entity;

import com.algashop.ordering.domain.model.exception.ProductOutOfStockException;
import com.algashop.ordering.domain.model.exception.ShoppingCartDoesNotContainItemException;
import com.algashop.ordering.domain.model.exception.ShoppingCartDoesNotContainProductException;
import com.algashop.ordering.domain.model.valueobject.Money;
import com.algashop.ordering.domain.model.valueobject.ProductName;
import com.algashop.ordering.domain.model.valueobject.Quantity;
import com.algashop.ordering.domain.model.valueobject.id.ShoppingCartItemId;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.Set;

import static com.algashop.ordering.domain.model.entity.ShoppingCartTestDataBuilder.*;
import static com.algashop.ordering.domain.model.exception.ErrorMessages.*;
import static com.algashop.ordering.domain.model.valueobject.ProductTestDataBuilder.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class ShoppingCartTest {

    @Test
    void shouldStartEmpty() {
        ShoppingCart cart = ShoppingCart.startShopping(CUSTOMER_ID);

        assertThat(cart.id()).isNotNull();
        assertThat(cart.customerId()).isEqualTo(CUSTOMER_ID);
        assertThat(cart.createdAt()).isNotNull();
        assertThat(cart.totalAmount()).isEqualTo(Money.ZERO);
        assertThat(cart.totalItems()).isEqualTo(Quantity.ZERO);
        assertThat(cart.isEmpty()).isTrue();
        assertThat(cart.items()).isEmpty();
    }

    @Test
    void shouldAddItemAndRecalculateTotals() {
        ShoppingCart cart = cartWithItem();

        ShoppingCartItem item = cart.findItem(PRODUCT_ID);
        assertThat(item.shoppingCartId()).isEqualTo(cart.id());
        assertThat(item.quantity()).isEqualTo(QUANTITY);
        assertThat(cart.isEmpty()).isFalse();
        assertThat(cart.totalItems()).isEqualTo(QUANTITY);
        assertThat(cart.totalAmount()).isEqualTo(ITEM_TOTAL_AMOUNT);
    }

    @Test
    void shouldNotAddOutOfStockProduct() {
        ShoppingCart cart = ShoppingCart.startShopping(CUSTOMER_ID);

        assertThatExceptionOfType(ProductOutOfStockException.class)
                .isThrownBy(() -> cart.addItem(outOfStockProduct().build(), QUANTITY))
                .withMessage(ERROR_PRODUCT_OUT_OF_STOCK, OUT_OF_STOCK_PRODUCT_ID);
        assertThat(cart.isEmpty()).isTrue();
    }

    @Test
    void shouldNotAddZeroQuantityOfProductAlreadyInCart() {
        ShoppingCart cart = cartWithItem();

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> cart.addItem(validProduct().build(), Quantity.ZERO))
                .withMessage(VALIDATION_ERROR_QUANTITY_MUST_BE_POSITIVE);
        assertThat(cart.totalItems()).isEqualTo(QUANTITY);
    }

    @Test
    void shouldSumQuantityAndRefreshItemWhenSameProductIsAddedTwice() {
        ShoppingCart cart = cartWithItem();

        cart.addItem(validProduct().name(new ProductName("Notebook Pro")).price(new Money("150.00")).build(),
                new Quantity(1));

        assertThat(cart.items()).hasSize(1);
        ShoppingCartItem item = cart.findItem(PRODUCT_ID);
        assertThat(item.quantity()).isEqualTo(new Quantity(3));
        assertThat(item.productName()).isEqualTo(new ProductName("Notebook Pro"));
        assertThat(item.price()).isEqualTo(new Money("150.00"));
        assertThat(item.isAvailable()).isTrue();
        assertThat(cart.totalItems()).isEqualTo(new Quantity(3));
        assertThat(cart.totalAmount()).isEqualTo(new Money("450.00"));
    }

    @Test
    void shouldAddDistinctItemsForDifferentProducts() {
        ShoppingCart cart = cartWithItem();

        cart.addItem(cheapProduct().build(), new Quantity(3));

        assertThat(cart.items()).hasSize(2);
        assertThat(cart.findItem(PRODUCT_ID).quantity()).isEqualTo(QUANTITY);
        assertThat(cart.findItem(CHEAP_PRODUCT_ID).quantity()).isEqualTo(new Quantity(3));
        assertThat(cart.totalItems()).isEqualTo(new Quantity(5));
        assertThat(cart.totalAmount()).isEqualTo(new Money("231.00"));
    }

    @Test
    void shouldRemoveItemAndRecalculateTotals() {
        ShoppingCart cart = cartWithItem();
        cart.addItem(cheapProduct().build(), new Quantity(3));

        cart.removeItem(cart.findItem(PRODUCT_ID).id());

        assertThat(cart.items()).containsExactly(cart.findItem(CHEAP_PRODUCT_ID));
        assertThat(cart.totalItems()).isEqualTo(new Quantity(3));
        assertThat(cart.totalAmount()).isEqualTo(new Money("30.00"));
    }

    @Test
    void shouldNotRemoveItemThatIsNotInCart() {
        ShoppingCart cart = cartWithItem();
        ShoppingCartItemId unknownId = new ShoppingCartItemId();

        assertThatExceptionOfType(ShoppingCartDoesNotContainItemException.class)
                .isThrownBy(() -> cart.removeItem(unknownId))
                .withMessage(ERROR_SHOPPING_CART_DOES_NOT_CONTAIN_ITEM, cart.id(), unknownId);
        assertThat(cart.items()).hasSize(1);
    }

    @Test
    void shouldEmptyCart() {
        ShoppingCart cart = cartWithItem();
        cart.addItem(cheapProduct().build(), new Quantity(3));

        cart.empty();

        assertThat(cart.isEmpty()).isTrue();
        assertThat(cart.items()).isEmpty();
        assertThat(cart.totalAmount()).isEqualTo(Money.ZERO);
        assertThat(cart.totalItems()).isEqualTo(Quantity.ZERO);
    }

    @Test
    void shouldRefreshItemAndRecalculateTotals() {
        ShoppingCart cart = cartWithItem();

        cart.refreshItem(validProduct().price(new Money("80.00")).inStock(false).build());

        ShoppingCartItem item = cart.findItem(PRODUCT_ID);
        assertThat(item.price()).isEqualTo(new Money("80.00"));
        assertThat(item.isAvailable()).isFalse();
        assertThat(cart.containsUnavailableItems()).isTrue();
        assertThat(cart.totalAmount()).isEqualTo(new Money("160.00"));
    }

    @Test
    void shouldNotRefreshItemOfProductThatIsNotInCart() {
        ShoppingCart cart = cartWithItem();

        assertThatExceptionOfType(ShoppingCartDoesNotContainProductException.class)
                .isThrownBy(() -> cart.refreshItem(cheapProduct().build()))
                .withMessage(ERROR_SHOPPING_CART_DOES_NOT_CONTAIN_PRODUCT, cart.id(), CHEAP_PRODUCT_ID);
    }

    @Test
    void shouldChangeItemQuantityAndRecalculateTotals() {
        ShoppingCart cart = cartWithItem();

        cart.changeItemQuantity(cart.findItem(PRODUCT_ID).id(), new Quantity(5));

        assertThat(cart.totalItems()).isEqualTo(new Quantity(5));
        assertThat(cart.totalAmount()).isEqualTo(new Money("502.50"));
    }

    @Test
    void shouldNotChangeItemQuantityToZero() {
        ShoppingCart cart = cartWithItem();
        ShoppingCartItemId itemId = cart.findItem(PRODUCT_ID).id();

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> cart.changeItemQuantity(itemId, Quantity.ZERO))
                .withMessage(VALIDATION_ERROR_QUANTITY_MUST_BE_POSITIVE);
        assertThat(cart.totalItems()).isEqualTo(QUANTITY);
    }

    @Test
    void shouldNotContainUnavailableItemsWhenAllAreInStock() {
        assertThat(cartWithItem().containsUnavailableItems()).isFalse();
    }

    @Test
    void shouldNotExposeMutableItems() {
        ShoppingCart cart = cartWithItem();
        Set<ShoppingCartItem> items = cart.items();
        ShoppingCartItem item = brandNewCartItem().build();

        assertThatExceptionOfType(UnsupportedOperationException.class).isThrownBy(() -> items.add(item));
    }

    @Test
    void shouldCompareById() {
        ShoppingCart.ExistingShoppingCartBuilder builder = ShoppingCart.existing().id(SHOPPING_CART_ID)
                .customerId(CUSTOMER_ID).totalAmount(Money.ZERO).totalItems(Quantity.ZERO)
                .createdAt(OffsetDateTime.now()).items(Set.of());
        ShoppingCart cart = builder.build();

        assertThat(cart).isEqualTo(builder.totalAmount(ITEM_TOTAL_AMOUNT).build())
                .hasSameHashCodeAs(builder.build())
                .isNotEqualTo(ShoppingCart.startShopping(CUSTOMER_ID))
                .isNotEqualTo(null);
    }
}
