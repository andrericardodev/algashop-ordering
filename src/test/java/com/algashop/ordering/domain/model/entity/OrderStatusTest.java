package com.algashop.ordering.domain.model.entity;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class OrderStatusTest {

    @ParameterizedTest
    @CsvSource(delimiter = '|', nullValues = "-", value = {
            "DRAFT    | PLACED,CANCELED",
            "PLACED   | PAID,CANCELED",
            "PAID     | READY,CANCELED",
            "READY    | CANCELED",
            "CANCELED | -"
    })
    void shouldOnlyAllowExpectedTransitions(OrderStatus current, String allowed) {
        String[] expected = allowed == null ? new String[0] : allowed.split(",");

        assertThat(OrderStatus.values())
                .filteredOn(current::canChangeTo)
                .extracting(Enum::name)
                .containsExactlyInAnyOrder(expected);
    }
}
