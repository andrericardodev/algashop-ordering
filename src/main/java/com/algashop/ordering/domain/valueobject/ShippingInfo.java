package com.algashop.ordering.domain.valueobject;

import lombok.Builder;

import java.util.Objects;

import static com.algashop.ordering.domain.exception.ErrorMessages.*;

@Builder(toBuilder = true)
public record ShippingInfo(FullName fullName, Document document, Phone phone, Address address) {

    public ShippingInfo {
        Objects.requireNonNull(fullName, VALIDATION_ERROR_FULLNAME_IS_NULL);
        Objects.requireNonNull(document, VALIDATION_ERROR_DOCUMENT_IS_NULL);
        Objects.requireNonNull(phone, VALIDATION_ERROR_PHONE_IS_NULL);
        Objects.requireNonNull(address, VALIDATION_ERROR_ADDRESS_IS_NULL);
    }
}
