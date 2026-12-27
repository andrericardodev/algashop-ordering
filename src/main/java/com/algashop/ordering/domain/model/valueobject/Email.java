package com.algashop.ordering.domain.model.valueobject;

import com.algashop.ordering.domain.model.utility.validator.FieldValidations;

import java.util.Objects;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.VALIDATION_ERROR_EMAIL_IS_INVALID;
import static com.algashop.ordering.domain.model.exception.ErrorMessages.VALIDATION_ERROR_EMAIL_IS_NULL;

public record Email(String value) {

    public Email {
        Objects.requireNonNull(value, VALIDATION_ERROR_EMAIL_IS_NULL);
        FieldValidations.requireValidEmail(value, VALIDATION_ERROR_EMAIL_IS_INVALID);
    }

    @Override
    public String toString() {
        return value;
    }
}
