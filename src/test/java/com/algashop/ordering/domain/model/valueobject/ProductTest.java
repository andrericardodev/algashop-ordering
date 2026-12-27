package com.algashop.ordering.domain.model.valueobject;

import com.algashop.ordering.domain.model.exception.ProductOutOfStockException;
import org.junit.jupiter.api.Test;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.*;
import static com.algashop.ordering.domain.model.valueobject.ProductTestDataBuilder.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class ProductTest {

    @Test
    void shouldCreateWithAllFields() {
        Product product = Product.builder().id(PRODUCT_ID).name(PRODUCT_NAME).price(PRICE).inStock(true).build();

        assertThat(product).isEqualTo(new Product(PRODUCT_ID, PRODUCT_NAME, PRICE, true));
    }

    @Test
    void shouldFailWhenAnyFieldIsNull() {
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new Product(null, PRODUCT_NAME, PRICE, true))
                .withMessage(VALIDATION_ERROR_PRODUCT_ID_IS_NULL);
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new Product(PRODUCT_ID, null, PRICE, true))
                .withMessage(VALIDATION_ERROR_PRODUCT_NAME_IS_NULL);
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new Product(PRODUCT_ID, PRODUCT_NAME, null, true))
                .withMessage(VALIDATION_ERROR_PRICE_IS_NULL);
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new Product(PRODUCT_ID, PRODUCT_NAME, PRICE, null))
                .withMessage(VALIDATION_ERROR_IN_STOCK_IS_NULL);
    }

    @Test
    void shouldPassStockCheckWhenInStock() {
        Product product = validProduct().build();

        assertThatCode(product::checkOutOfStock).doesNotThrowAnyException();
    }

    @Test
    void shouldFailStockCheckWhenOutOfStock() {
        Product product = outOfStockProduct().build();

        assertThatExceptionOfType(ProductOutOfStockException.class)
                .isThrownBy(product::checkOutOfStock)
                .withMessage(ERROR_PRODUCT_OUT_OF_STOCK, OUT_OF_STOCK_PRODUCT_ID);
    }
}
