package com.algashop.ordering.domain.valueobject;

import lombok.Builder;

import java.util.Objects;

import static com.algashop.ordering.domain.exception.ErrorMessages.*;

@Builder(toBuilder = true)
public record Address(String street, String number, String complement, String neighborhood,
                      String city, String state, ZipCode zipCode) {

    public Address {
        street = requireNonBlank(street, VALIDATION_ERROR_STREET_IS_NULL, VALIDATION_ERROR_STREET_IS_BLANK);
        number = requireNonBlank(number, VALIDATION_ERROR_NUMBER_IS_NULL, VALIDATION_ERROR_NUMBER_IS_BLANK);
        neighborhood = requireNonBlank(neighborhood, VALIDATION_ERROR_NEIGHBORHOOD_IS_NULL,
                VALIDATION_ERROR_NEIGHBORHOOD_IS_BLANK);
        city = requireNonBlank(city, VALIDATION_ERROR_CITY_IS_NULL, VALIDATION_ERROR_CITY_IS_BLANK);
        state = requireNonBlank(state, VALIDATION_ERROR_STATE_IS_NULL, VALIDATION_ERROR_STATE_IS_BLANK);
        Objects.requireNonNull(zipCode, VALIDATION_ERROR_ZIP_CODE_IS_NULL);
        complement = complement == null || complement.isBlank() ? null : complement.trim();
    }

    private static String requireNonBlank(String value, String nullMessage, String blankMessage) {
        Objects.requireNonNull(value, nullMessage);
        if (value.isBlank()) {
            throw new IllegalArgumentException(blankMessage);
        }
        return value.trim();
    }

    @Override
    public String toString() {
        String line = street + ", " + number + (complement == null ? "" : " - " + complement);
        return line + ", " + neighborhood + ", " + city + " - " + state + ", " + zipCode;
    }
}
