package com.algashop.ordering.domain.model.valueobject;

import lombok.Builder;

import java.util.Objects;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.*;

@Builder(toBuilder = true)
public record Billing(Recipient recipient, Email email, Address address) {

    public Billing {
        Objects.requireNonNull(recipient, VALIDATION_ERROR_RECIPIENT_IS_NULL);
        Objects.requireNonNull(email, VALIDATION_ERROR_EMAIL_IS_NULL);
        Objects.requireNonNull(address, VALIDATION_ERROR_ADDRESS_IS_NULL);
    }
}
