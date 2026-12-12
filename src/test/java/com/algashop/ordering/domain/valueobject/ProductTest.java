package com.algashop.ordering.domain.valueobject;

import com.algashop.ordering.domain.valueobject.id.ProductId;
import com.algashop.ordering.domain.exception.ProductOutOfStockException;
import org.junit.jupiter.api.Test;

import static com.algashop.ordering.domain.exception.ErrorMessages.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class ProductTest {

    private static final ProductId ID = new ProductId();
    private static final ProductName NAME = new ProductName("Notebook");
    private static final Money PRICE = new Money("100.50");

    @Test
    void shouldCreateWithAllFields() {
        Product product = Product.builder().id(ID).name(NAME).price(PRICE).inStock(true).build();

        assertThat(product).isEqualTo(new Product(ID, NAME, PRICE, true));
    }

    @Test
    void shouldFailWhenAnyFieldIsNull() {
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new Product(null, NAME, PRICE, true))
                .withMessage(VALIDATION_ERROR_PRODUCT_ID_IS_NULL);
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new Product(ID, null, PRICE, true))
                .withMessage(VALIDATION_ERROR_PRODUCT_NAME_IS_NULL);
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new Product(ID, NAME, null, true))
                .withMessage(VALIDATION_ERROR_PRICE_IS_NULL);
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new Product(ID, NAME, PRICE, null))
                .withMessage(VALIDATION_ERROR_IN_STOCK_IS_NULL);
    }

    @Test
    void shouldPassStockCheckWhenInStock() {
        Product product = new Product(ID, NAME, PRICE, true);

        assertThatCode(product::checkOutOfStock).doesNotThrowAnyException();
    }

    @Test
    void shouldFailStockCheckWhenOutOfStock() {
        Product product = new Product(ID, NAME, PRICE, false);

        assertThatExceptionOfType(ProductOutOfStockException.class)
                .isThrownBy(product::checkOutOfStock)
                .withMessage(ERROR_PRODUCT_OUT_OF_STOCK, ID);
    }
}
