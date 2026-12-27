package com.algashop.ordering.domain.model.valueobject.id;

import com.algashop.ordering.domain.model.utility.IdGenerator;

import java.util.Objects;
import java.util.UUID;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.VALIDATION_ERROR_ID_IS_NULL;

public record CustomerId(UUID value) {

    public CustomerId {
        Objects.requireNonNull(value, VALIDATION_ERROR_ID_IS_NULL);
    }

    public CustomerId() {
        this(IdGenerator.generateTimeBasedUUID());
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
