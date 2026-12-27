package com.algashop.ordering.domain.model.valueobject;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.VALIDATION_ERROR_PRODUCT_NAME_IS_BLANK;
import static com.algashop.ordering.domain.model.exception.ErrorMessages.VALIDATION_ERROR_PRODUCT_NAME_IS_NULL;
import static com.algashop.ordering.domain.model.utility.validator.FieldValidations.requireNonBlank;

public record ProductName(String value) {

    public ProductName {
        value = requireNonBlank(value, VALIDATION_ERROR_PRODUCT_NAME_IS_NULL,
                VALIDATION_ERROR_PRODUCT_NAME_IS_BLANK);
    }

    @Override
    public String toString() {
        return value;
    }
}
