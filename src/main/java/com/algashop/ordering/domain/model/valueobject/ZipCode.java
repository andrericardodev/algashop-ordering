package com.algashop.ordering.domain.model.valueobject;

import java.util.Objects;
import java.util.regex.Pattern;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.VALIDATION_ERROR_ZIP_CODE_IS_INVALID;
import static com.algashop.ordering.domain.model.exception.ErrorMessages.VALIDATION_ERROR_ZIP_CODE_IS_NULL;

public record ZipCode(String value) {

    private static final Pattern FORMAT = Pattern.compile("\\d{5}");

    public ZipCode {
        Objects.requireNonNull(value, VALIDATION_ERROR_ZIP_CODE_IS_NULL);
        value = value.trim();
        if (!FORMAT.matcher(value).matches()) {
            throw new IllegalArgumentException(VALIDATION_ERROR_ZIP_CODE_IS_INVALID);
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
