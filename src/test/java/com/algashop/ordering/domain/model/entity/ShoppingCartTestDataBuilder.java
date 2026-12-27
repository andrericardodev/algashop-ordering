package com.algashop.ordering.domain.model.entity;

import com.algashop.ordering.domain.model.valueobject.Money;
import com.algashop.ordering.domain.model.valueobject.Quantity;
import com.algashop.ordering.domain.model.valueobject.id.CustomerId;
import com.algashop.ordering.domain.model.valueobject.id.ShoppingCartId;

import static com.algashop.ordering.domain.model.valueobject.ProductTestDataBuilder.*;

public final class ShoppingCartTestDataBuilder {

    public static final ShoppingCartId SHOPPING_CART_ID = new ShoppingCartId();
    public static final CustomerId CUSTOMER_ID = new CustomerId();
    public static final Quantity QUANTITY = new Quantity(2);
    /** {@link #QUANTITY} of a valid product. */
    public static final Money ITEM_TOTAL_AMOUNT = new Money("201.00");

    private ShoppingCartTestDataBuilder() {
    }

    public static ShoppingCartItem.BrandNewShoppingCartItemBuilder brandNewCartItem() {
        return ShoppingCartItem.brandNew().shoppingCartId(SHOPPING_CART_ID).productId(PRODUCT_ID)
                .productName(PRODUCT_NAME).price(PRICE).quantity(QUANTITY).available(true);
    }

    /** Cart with {@link #QUANTITY} of a valid product. */
    public static ShoppingCart cartWithItem() {
        ShoppingCart cart = ShoppingCart.startShopping(CUSTOMER_ID);
        cart.addItem(validProduct().build(), QUANTITY);
        return cart;
    }
}
