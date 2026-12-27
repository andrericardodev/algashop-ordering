package com.algashop.ordering.domain.model.valueobject;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.VALIDATION_ERROR_DOCUMENT_IS_BLANK;
import static com.algashop.ordering.domain.model.exception.ErrorMessages.VALIDATION_ERROR_DOCUMENT_IS_NULL;
import static com.algashop.ordering.domain.model.utility.validator.FieldValidations.requireNonBlank;

public record Document(String value) {

    public Document {
        value = requireNonBlank(value, VALIDATION_ERROR_DOCUMENT_IS_NULL, VALIDATION_ERROR_DOCUMENT_IS_BLANK);
    }

    @Override
    public String toString() {
        return value;
    }
}
