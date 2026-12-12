package com.algashop.ordering.domain.valueobject;

import java.util.Objects;

import static com.algashop.ordering.domain.exception.ErrorMessages.*;

public record FullName(String firstName, String lastName) {

    public FullName {
        Objects.requireNonNull(firstName, VALIDATION_ERROR_FIRST_NAME_IS_NULL);
        Objects.requireNonNull(lastName, VALIDATION_ERROR_LAST_NAME_IS_NULL);
        if (firstName.isBlank()) {
            throw new IllegalArgumentException(VALIDATION_ERROR_FIRST_NAME_IS_BLANK);
        }
        if (lastName.isBlank()) {
            throw new IllegalArgumentException(VALIDATION_ERROR_LAST_NAME_IS_BLANK);
        }
        firstName = firstName.trim();
        lastName = lastName.trim();
    }

    @Override
    public String toString() {
        return firstName + " " + lastName;
    }
}
