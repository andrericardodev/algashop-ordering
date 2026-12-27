package com.algashop.ordering.domain.model.valueobject;

import lombok.Builder;

import java.util.Objects;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.*;

@Builder(toBuilder = true)
public record Recipient(FullName fullName, Document document, Phone phone) {

    public Recipient {
        Objects.requireNonNull(fullName, VALIDATION_ERROR_FULLNAME_IS_NULL);
        Objects.requireNonNull(document, VALIDATION_ERROR_DOCUMENT_IS_NULL);
        Objects.requireNonNull(phone, VALIDATION_ERROR_PHONE_IS_NULL);
    }
}
