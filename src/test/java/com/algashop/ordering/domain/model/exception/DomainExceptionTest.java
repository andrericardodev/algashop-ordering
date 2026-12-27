package com.algashop.ordering.domain.model.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DomainExceptionTest {

    @Test
    void shouldCreateWithMessage() {
        DomainException exception = new DomainException("domain error");

        assertThat(exception)
                .isInstanceOf(RuntimeException.class)
                .hasMessage("domain error")
                .hasNoCause();
    }

    @Test
    void shouldCreateWithMessageAndCause() {
        IllegalStateException cause = new IllegalStateException("root cause");

        DomainException exception = new DomainException("domain error", cause);

        assertThat(exception)
                .hasMessage("domain error")
                .hasCause(cause);
    }
}
