package com.algashop.ordering.domain.model.valueobject.id;

import com.algashop.ordering.domain.model.utility.IdGenerator;
import io.hypersistence.tsid.TSID;

import java.util.Objects;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.VALIDATION_ERROR_ID_IS_NULL;

public record OrderItemId(TSID value) {

    public OrderItemId {
        Objects.requireNonNull(value, VALIDATION_ERROR_ID_IS_NULL);
    }

    public OrderItemId() {
        this(IdGenerator.generateTSID());
    }

    public OrderItemId(long value) {
        this(TSID.from(value));
    }

    public OrderItemId(String value) {
        this(TSID.from(Objects.requireNonNull(value, VALIDATION_ERROR_ID_IS_NULL)));
    }

    public long toLong() {
        return value.toLong();
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
