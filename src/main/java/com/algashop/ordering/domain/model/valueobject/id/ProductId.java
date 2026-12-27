package com.algashop.ordering.domain.model.valueobject.id;

import com.algashop.ordering.domain.model.utility.IdGenerator;

import java.util.Objects;
import java.util.UUID;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.VALIDATION_ERROR_ID_IS_NULL;

public record ProductId(UUID value) {

    public ProductId {
        Objects.requireNonNull(value, VALIDATION_ERROR_ID_IS_NULL);
    }

    public ProductId() {
        this(IdGenerator.generateTimeBasedUUID());
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
