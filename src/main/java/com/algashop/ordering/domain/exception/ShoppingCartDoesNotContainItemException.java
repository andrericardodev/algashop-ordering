package com.algashop.ordering.domain.exception;

import com.algashop.ordering.domain.valueobject.id.ShoppingCartId;
import com.algashop.ordering.domain.valueobject.id.ShoppingCartItemId;

import static com.algashop.ordering.domain.exception.ErrorMessages.ERROR_SHOPPING_CART_DOES_NOT_CONTAIN_ITEM;

public class ShoppingCartDoesNotContainItemException extends DomainException {

    public ShoppingCartDoesNotContainItemException(ShoppingCartId shoppingCartId,
                                                   ShoppingCartItemId shoppingCartItemId) {
        super(String.format(ERROR_SHOPPING_CART_DOES_NOT_CONTAIN_ITEM, shoppingCartId, shoppingCartItemId));
    }

}
