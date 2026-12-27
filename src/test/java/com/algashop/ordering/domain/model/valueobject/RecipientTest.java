package com.algashop.ordering.domain.model.valueobject;

import org.junit.jupiter.api.Test;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class RecipientTest {

    private static final FullName FULL_NAME = new FullName("John", "Doe");
    private static final Document DOCUMENT = new Document("255-08-0578");
    private static final Phone PHONE = new Phone("478-256-2504");

    @Test
    void shouldCreateWithAllFields() {
        Recipient recipient = Recipient.builder()
                .fullName(FULL_NAME)
                .document(DOCUMENT)
                .phone(PHONE)
                .build();

        assertThat(recipient).isEqualTo(new Recipient(FULL_NAME, DOCUMENT, PHONE));
    }

    @Test
    void shouldFailWhenAnyFieldIsNull() {
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new Recipient(null, DOCUMENT, PHONE))
                .withMessage(VALIDATION_ERROR_FULLNAME_IS_NULL);
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new Recipient(FULL_NAME, null, PHONE))
                .withMessage(VALIDATION_ERROR_DOCUMENT_IS_NULL);
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new Recipient(FULL_NAME, DOCUMENT, null))
                .withMessage(VALIDATION_ERROR_PHONE_IS_NULL);
    }
}
