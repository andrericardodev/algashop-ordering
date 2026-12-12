package com.algashop.ordering.domain.valueobject.id;

import com.algashop.ordering.domain.utility.IdGenerator;
import io.hypersistence.tsid.TSID;

import java.util.Objects;

import static com.algashop.ordering.domain.exception.ErrorMessages.VALIDATION_ERROR_ID_IS_NULL;

public record OrderItemId(TSID value) {

    public OrderItemId {
        Objects.requireNonNull(value, VALIDATION_ERROR_ID_IS_NULL);
    }

    public OrderItemId() {
        this(IdGenerator.generateTSID());
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
