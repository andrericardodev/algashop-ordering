package com.algashop.ordering.domain.model.valueobject;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.*;
import static com.algashop.ordering.domain.model.valueobject.AddressTestDataBuilder.validAddress;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class ShippingTest {

    private static final Recipient RECIPIENT =
            new Recipient(new FullName("John", "Doe"), new Document("255-08-0578"), new Phone("478-256-2504"));
    private static final Address ADDRESS = validAddress().build();
    private static final Money COST = new Money("15.00");
    private static final LocalDate PAST_DATE = LocalDate.of(2025, 1, 15);

    @Test
    void shouldCreateWithAllFieldsEvenWithPastDate() {
        Shipping shipping = Shipping.builder()
                .recipient(RECIPIENT)
                .address(ADDRESS)
                .cost(COST)
                .expectedDeliveryDate(PAST_DATE)
                .build();

        assertThat(shipping).isEqualTo(new Shipping(RECIPIENT, ADDRESS, COST, PAST_DATE));
    }

    @Test
    void shouldFailWhenAnyFieldIsNull() {
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new Shipping(null, ADDRESS, COST, PAST_DATE))
                .withMessage(VALIDATION_ERROR_RECIPIENT_IS_NULL);
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new Shipping(RECIPIENT, null, COST, PAST_DATE))
                .withMessage(VALIDATION_ERROR_ADDRESS_IS_NULL);
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new Shipping(RECIPIENT, ADDRESS, null, PAST_DATE))
                .withMessage(VALIDATION_ERROR_SHIPPING_COST_IS_NULL);
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new Shipping(RECIPIENT, ADDRESS, COST, null))
                .withMessage(VALIDATION_ERROR_EXPECTED_DELIVERY_DATE_IS_NULL);
    }

    @Test
    void shouldTellWhetherDeliveryIsExpectedBeforeDate() {
        Shipping shipping = new Shipping(RECIPIENT, ADDRESS, COST, PAST_DATE);

        assertThat(shipping.isExpectedBefore(PAST_DATE.plusDays(1))).isTrue();
        assertThat(shipping.isExpectedBefore(PAST_DATE)).isFalse();
        assertThat(shipping.isExpectedBefore(PAST_DATE.minusDays(1))).isFalse();
    }
}
