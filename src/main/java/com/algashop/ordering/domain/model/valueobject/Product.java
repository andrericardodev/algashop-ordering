package com.algashop.ordering.domain.model.valueobject;

import com.algashop.ordering.domain.model.valueobject.id.ProductId;
import com.algashop.ordering.domain.model.exception.ProductOutOfStockException;
import lombok.Builder;

import java.util.Objects;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.*;

@Builder(toBuilder = true)
public record Product(ProductId id, ProductName name, Money price, Boolean inStock) {

    public Product {
        Objects.requireNonNull(id, VALIDATION_ERROR_PRODUCT_ID_IS_NULL);
        Objects.requireNonNull(name, VALIDATION_ERROR_PRODUCT_NAME_IS_NULL);
        Objects.requireNonNull(price, VALIDATION_ERROR_PRICE_IS_NULL);
        Objects.requireNonNull(inStock, VALIDATION_ERROR_IN_STOCK_IS_NULL);
    }

    public void checkOutOfStock() {
        if (Boolean.FALSE.equals(inStock)) {
            throw new ProductOutOfStockException(id);
        }
    }
}
