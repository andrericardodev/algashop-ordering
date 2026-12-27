package com.algashop.ordering.domain.model.utility.validator;

import org.apache.commons.validator.routines.EmailValidator;

import java.util.Objects;

public final class FieldValidations {

    private FieldValidations() {}

    public static void requireValidEmail(String email, String errorMessage) {
        Objects.requireNonNull(email, errorMessage);

        if (email.isBlank() || !EmailValidator.getInstance().isValid(email)) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    public static String requireNonBlank(String value, String nullMessage, String blankMessage) {
        Objects.requireNonNull(value, nullMessage);
        if (value.isBlank()) {
            throw new IllegalArgumentException(blankMessage);
        }
        return value.trim();
    }
}
