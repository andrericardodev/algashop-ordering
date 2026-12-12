package com.algashop.ordering.domain.valueobject;

import static com.algashop.ordering.domain.exception.ErrorMessages.VALIDATION_ERROR_PHONE_IS_BLANK;
import static com.algashop.ordering.domain.exception.ErrorMessages.VALIDATION_ERROR_PHONE_IS_NULL;
import static com.algashop.ordering.domain.utility.validator.FieldValidations.requireNonBlank;

public record Phone(String value) {

    public Phone {
        value = requireNonBlank(value, VALIDATION_ERROR_PHONE_IS_NULL, VALIDATION_ERROR_PHONE_IS_BLANK);
    }

    @Override
    public String toString() {
        return value;
    }
}
