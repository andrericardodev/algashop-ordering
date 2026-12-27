package com.algashop.ordering.domain.model.valueobject;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.*;
import static com.algashop.ordering.domain.model.utility.validator.FieldValidations.requireNonBlank;

public record FullName(String firstName, String lastName) {

    public FullName {
        firstName = requireNonBlank(firstName, VALIDATION_ERROR_FIRST_NAME_IS_NULL,
                VALIDATION_ERROR_FIRST_NAME_IS_BLANK);
        lastName = requireNonBlank(lastName, VALIDATION_ERROR_LAST_NAME_IS_NULL,
                VALIDATION_ERROR_LAST_NAME_IS_BLANK);
    }

    @Override
    public String toString() {
        return firstName + " " + lastName;
    }
}
