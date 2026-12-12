package com.algashop.ordering.domain.utility.validator;

import org.apache.commons.validator.routines.EmailValidator;

import java.util.Objects;

public final class FieldValidations {

    private FieldValidations() {}

    public static void requiresValidEmail(String email, String errorMessage) {
        Objects.requireNonNull(email, errorMessage);

        if (email.isBlank() || !EmailValidator.getInstance().isValid(email)) {
            throw new IllegalArgumentException(errorMessage);
        }
    }
}
