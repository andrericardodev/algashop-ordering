package com.algashop.ordering.domain.valueobject;

import org.junit.jupiter.api.Test;

import static com.algashop.ordering.domain.exception.ErrorMessages.*;
import static com.algashop.ordering.domain.valueobject.AddressTestDataBuilder.validAddress;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class ShippingInfoTest {

    private static final FullName FULL_NAME = new FullName("John", "Doe");
    private static final Document DOCUMENT = new Document("255-08-0578");
    private static final Phone PHONE = new Phone("478-256-2504");
    private static final Address ADDRESS = validAddress().build();

    @Test
    void shouldCreateWithAllFields() {
        ShippingInfo info = ShippingInfo.builder()
                .fullName(FULL_NAME)
                .document(DOCUMENT)
                .phone(PHONE)
                .address(ADDRESS)
                .build();

        assertThat(info).isEqualTo(new ShippingInfo(FULL_NAME, DOCUMENT, PHONE, ADDRESS));
    }

    @Test
    void shouldFailWhenAnyFieldIsNull() {
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new ShippingInfo(null, DOCUMENT, PHONE, ADDRESS))
                .withMessage(VALIDATION_ERROR_FULLNAME_IS_NULL);
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new ShippingInfo(FULL_NAME, null, PHONE, ADDRESS))
                .withMessage(VALIDATION_ERROR_DOCUMENT_IS_NULL);
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new ShippingInfo(FULL_NAME, DOCUMENT, null, ADDRESS))
                .withMessage(VALIDATION_ERROR_PHONE_IS_NULL);
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new ShippingInfo(FULL_NAME, DOCUMENT, PHONE, null))
                .withMessage(VALIDATION_ERROR_ADDRESS_IS_NULL);
    }
}
