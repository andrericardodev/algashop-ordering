package com.algashop.ordering.domain.model.valueobject;

public final class AddressTestDataBuilder {

    private AddressTestDataBuilder() {
    }

    public static Address.AddressBuilder validAddress() {
        return Address.builder()
                .street("Bourbon Street")
                .number("1134")
                .complement("Apt. 114")
                .neighborhood("North Ville")
                .city("York")
                .state("South California")
                .zipCode(new ZipCode("12345"));
    }
}
