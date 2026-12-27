package com.algashop.ordering.domain.model.valueobject;

import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneOffset;
import java.util.Objects;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.VALIDATION_ERROR_BIRTHDATE_IS_NULL;
import static com.algashop.ordering.domain.model.exception.ErrorMessages.VALIDATION_ERROR_BIRTHDATE_MUST_BE_IN_PAST;

public record BirthDate(LocalDate value) {

    public BirthDate {
        Objects.requireNonNull(value, VALIDATION_ERROR_BIRTHDATE_IS_NULL);
        if (value.isAfter(LocalDate.now(ZoneOffset.UTC))) {
            throw new IllegalArgumentException(VALIDATION_ERROR_BIRTHDATE_MUST_BE_IN_PAST);
        }
    }

    public int age() {
        return Period.between(value, LocalDate.now(ZoneOffset.UTC)).getYears();
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
