package com.algashop.ordering.domain.valueobject;

import com.algashop.ordering.domain.utility.IdGenerator;

import java.util.Objects;
import java.util.UUID;

import static com.algashop.ordering.domain.exception.ErrorMessages.VALIDATION_ERROR_ID_IS_NULL;

public record OrderId(UUID value) {

    public OrderId {
        Objects.requireNonNull(value, VALIDATION_ERROR_ID_IS_NULL);
    }

    public OrderId() {
        this(IdGenerator.generateTimeBasedUUID());
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
