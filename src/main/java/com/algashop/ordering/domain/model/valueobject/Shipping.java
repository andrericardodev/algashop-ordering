package com.algashop.ordering.domain.model.valueobject;

import lombok.Builder;

import java.time.LocalDate;
import java.util.Objects;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.*;

/** Accepts past delivery dates, since orders already delivered must be restorable. */
@Builder(toBuilder = true)
public record Shipping(Recipient recipient, Address address, Money cost, LocalDate expectedDeliveryDate) {

    public Shipping {
        Objects.requireNonNull(recipient, VALIDATION_ERROR_RECIPIENT_IS_NULL);
        Objects.requireNonNull(address, VALIDATION_ERROR_ADDRESS_IS_NULL);
        Objects.requireNonNull(cost, VALIDATION_ERROR_SHIPPING_COST_IS_NULL);
        Objects.requireNonNull(expectedDeliveryDate, VALIDATION_ERROR_EXPECTED_DELIVERY_DATE_IS_NULL);
    }

    public boolean isExpectedBefore(LocalDate date) {
        return expectedDeliveryDate.isBefore(date);
    }
}
