package com.algashop.ordering.domain.model.valueobject;

import com.algashop.ordering.domain.model.valueobject.id.ProductId;

import java.util.UUID;

/** Each example product has its own fixed id, so tests can tell them apart and recognize them again. */
public final class ProductTestDataBuilder {

    public static final ProductId PRODUCT_ID = new ProductId(UUID.fromString("0193f0a0-0000-7000-8000-000000000001"));
    public static final ProductName PRODUCT_NAME = new ProductName("Notebook");
    public static final Money PRICE = new Money("100.50");

    public static final ProductId CHEAP_PRODUCT_ID =
            new ProductId(UUID.fromString("0193f0a0-0000-7000-8000-000000000002"));
    public static final ProductName CHEAP_PRODUCT_NAME = new ProductName("Mouse");
    public static final Money CHEAP_PRICE = new Money("10.00");

    public static final ProductId OUT_OF_STOCK_PRODUCT_ID =
            new ProductId(UUID.fromString("0193f0a0-0000-7000-8000-000000000003"));

    private ProductTestDataBuilder() {
    }

    public static Product.ProductBuilder validProduct() {
        return Product.builder().id(PRODUCT_ID).name(PRODUCT_NAME).price(PRICE).inStock(true);
    }

    /** Another product, cheaper than {@link #validProduct()}. */
    public static Product.ProductBuilder cheapProduct() {
        return Product.builder().id(CHEAP_PRODUCT_ID).name(CHEAP_PRODUCT_NAME).price(CHEAP_PRICE).inStock(true);
    }

    /** A third product, out of stock. */
    public static Product.ProductBuilder outOfStockProduct() {
        return Product.builder().id(OUT_OF_STOCK_PRODUCT_ID).name(new ProductName("Keyboard"))
                .price(new Money("50.00")).inStock(false);
    }
}
