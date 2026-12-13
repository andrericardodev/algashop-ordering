package com.algashop.ordering.domain.valueobject;

import com.algashop.ordering.domain.valueobject.id.ProductId;

public final class ProductTestDataBuilder {

    public static final ProductId PRODUCT_ID = new ProductId();
    public static final ProductName PRODUCT_NAME = new ProductName("Notebook");
    public static final Money PRICE = new Money("100.50");

    private ProductTestDataBuilder() {
    }

    public static Product.ProductBuilder validProduct() {
        return Product.builder().id(PRODUCT_ID).name(PRODUCT_NAME).price(PRICE).inStock(true);
    }

    /** {@link #validProduct()}, but out of stock. */
    public static Product.ProductBuilder outOfStockProduct() {
        return validProduct().inStock(false);
    }

    /** Another product, cheaper than {@link #validProduct()}, with a new id on each call. */
    public static Product.ProductBuilder cheapProduct() {
        return Product.builder().id(new ProductId()).name(new ProductName("Mouse")).price(new Money("10.00"))
                .inStock(true);
    }
}
