package com.algashop.ordering.domain.valueobject;

import java.util.Objects;

import static com.algashop.ordering.domain.exception.ErrorMessages.VALIDATION_ERROR_PHONE_IS_BLANK;
import static com.algashop.ordering.domain.exception.ErrorMessages.VALIDATION_ERROR_PHONE_IS_NULL;

public record Phone(String value) {

    public Phone {
        Objects.requireNonNull(value, VALIDATION_ERROR_PHONE_IS_NULL);
        if (value.isBlank()) {
            throw new IllegalArgumentException(VALIDATION_ERROR_PHONE_IS_BLANK);
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
