package com.algashop.ordering.domain.valueobject;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.function.BiFunction;
import java.util.stream.Stream;

import static com.algashop.ordering.domain.exception.ErrorMessages.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.junit.jupiter.api.Named.named;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class AddressTest {

    private static Address.AddressBuilder validAddress() {
        return Address.builder()
                .street("Bourbon Street")
                .number("1134")
                .complement("Apt. 114")
                .neighborhood("North Ville")
                .city("York")
                .state("South California")
                .zipCode(new ZipCode("12345"));
    }

    @Test
    void shouldTrimFields() {
        Address address = validAddress()
                .street("  Bourbon Street ")
                .number(" 1134 ")
                .complement(" Apt. 114 ")
                .neighborhood(" North Ville ")
                .city(" York ")
                .state(" South California ")
                .build();

        assertThat(address).isEqualTo(validAddress().build());
    }

    @Test
    void shouldFormatToString() {
        assertThat(validAddress().build())
                .hasToString("Bourbon Street, 1134 - Apt. 114, North Ville, York - South California, 12345");
        assertThat(validAddress().complement(null).build())
                .hasToString("Bourbon Street, 1134, North Ville, York - South California, 12345");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " ", "  \t"})
    void shouldAcceptMissingComplementAsNull(String complement) {
        assertThat(validAddress().complement(complement).build().complement()).isNull();
    }

    @Test
    void shouldCreateModifiedCopyWithToBuilder() {
        Address original = validAddress().build();

        Address changed = original.toBuilder().number("2000").build();

        assertThat(changed.number()).isEqualTo("2000");
        assertThat(original.number()).isEqualTo("1134");
        assertThat(changed).isNotEqualTo(original);
    }

    @Test
    void shouldFailWhenZipCodeIsNull() {
        Address.AddressBuilder builder = validAddress().zipCode(null);

        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(builder::build)
                .withMessage(VALIDATION_ERROR_ZIP_CODE_IS_NULL);
    }

    static Stream<Arguments> requiredTextFields() {
        return Stream.of(
                field("street", Address.AddressBuilder::street,
                        VALIDATION_ERROR_STREET_IS_NULL, VALIDATION_ERROR_STREET_IS_BLANK),
                field("number", Address.AddressBuilder::number,
                        VALIDATION_ERROR_NUMBER_IS_NULL, VALIDATION_ERROR_NUMBER_IS_BLANK),
                field("neighborhood", Address.AddressBuilder::neighborhood,
                        VALIDATION_ERROR_NEIGHBORHOOD_IS_NULL, VALIDATION_ERROR_NEIGHBORHOOD_IS_BLANK),
                field("city", Address.AddressBuilder::city,
                        VALIDATION_ERROR_CITY_IS_NULL, VALIDATION_ERROR_CITY_IS_BLANK),
                field("state", Address.AddressBuilder::state,
                        VALIDATION_ERROR_STATE_IS_NULL, VALIDATION_ERROR_STATE_IS_BLANK)
        );
    }

    private static Arguments field(String name, BiFunction<Address.AddressBuilder, String, Address.AddressBuilder> setter,
                                   String nullMessage, String blankMessage) {
        return arguments(named(name, setter), nullMessage, blankMessage);
    }

    @ParameterizedTest
    @MethodSource("requiredTextFields")
    void shouldFailWhenRequiredFieldIsNull(BiFunction<Address.AddressBuilder, String, Address.AddressBuilder> setter,
                                           String nullMessage, String blankMessage) {
        Address.AddressBuilder builder = setter.apply(validAddress(), null);

        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(builder::build)
                .withMessage(nullMessage);
    }

    @ParameterizedTest
    @MethodSource("requiredTextFields")
    void shouldFailWhenRequiredFieldIsBlank(BiFunction<Address.AddressBuilder, String, Address.AddressBuilder> setter,
                                            String nullMessage, String blankMessage) {
        Address.AddressBuilder builder = setter.apply(validAddress(), "  ");

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(builder::build)
                .withMessage(blankMessage);
    }
}
