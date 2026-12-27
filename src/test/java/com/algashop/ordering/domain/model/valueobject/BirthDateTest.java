package com.algashop.ordering.domain.model.valueobject;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.ZoneOffset;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.VALIDATION_ERROR_BIRTHDATE_IS_NULL;
import static com.algashop.ordering.domain.model.exception.ErrorMessages.VALIDATION_ERROR_BIRTHDATE_MUST_BE_IN_PAST;
import static org.assertj.core.api.Assertions.*;

class BirthDateTest {

    @Test
    void shouldAcceptToday() {
        assertThatNoException().isThrownBy(() -> new BirthDate(LocalDate.now(ZoneOffset.UTC)));
    }

    @Test
    void shouldUseIsoDateAsStringRepresentation() {
        assertThat(new BirthDate(LocalDate.of(1991, 7, 5))).hasToString("1991-07-05");
    }

    @Test
    void shouldCalculateAge() {
        LocalDate date = LocalDate.now(ZoneOffset.UTC).minusYears(30);

        assertThat(new BirthDate(date).age()).isEqualTo(30);
        assertThat(new BirthDate(date.plusDays(1)).age()).isEqualTo(29);
    }

    @Test
    void shouldFailWhenValueIsNull() {
        assertThatExceptionOfType(NullPointerException.class)
                .isThrownBy(() -> new BirthDate(null))
                .withMessage(VALIDATION_ERROR_BIRTHDATE_IS_NULL);
    }

    @Test
    void shouldFailWhenDateIsInTheFuture() {
        LocalDate tomorrow = LocalDate.now(ZoneOffset.UTC).plusDays(1);

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> new BirthDate(tomorrow))
                .withMessage(VALIDATION_ERROR_BIRTHDATE_MUST_BE_IN_PAST);
    }
}
