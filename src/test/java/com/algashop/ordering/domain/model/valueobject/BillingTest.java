package com.algashop.ordering.domain.model.valueobject;

import org.junit.jupiter.api.Test;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.*;
import static com.algashop.ordering.domain.model.valueobject.AddressTestDataBuilder.validAddress;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class BillingTest {

    private static final Recipient RECIPIENT =
            new Recipient(new FullName("John", "Doe"), new Document("255-08-0578"), new Phone("478-256-2504"));
    private static final Email EMAIL = new Email("john.doe@email.com");
    private static final Address ADDRESS = validAddress().build();

    @Test
    void shouldCreateWithAllFields() {
        Billing billing = Billing.builder()
                .recipient(RECIPIENT)
                .email(EMAIL)
                .address(ADDRESS)
                .build();

        assertThat(billing).isEqualTo(new Billing(RECIPIENT, EMAIL, ADDRESS));
    }

    @Test
    void shouldFailWhenAnyFieldIsNull() {
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new Billing(null, EMAIL, ADDRESS))
                .withMessage(VALIDATION_ERROR_RECIPIENT_IS_NULL);
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new Billing(RECIPIENT, null, ADDRESS))
                .withMessage(VALIDATION_ERROR_EMAIL_IS_NULL);
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new Billing(RECIPIENT, EMAIL, null))
                .withMessage(VALIDATION_ERROR_ADDRESS_IS_NULL);
    }
}
