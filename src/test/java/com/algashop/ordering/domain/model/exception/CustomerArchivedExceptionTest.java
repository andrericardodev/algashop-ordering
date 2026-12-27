package com.algashop.ordering.domain.model.exception;

import org.junit.jupiter.api.Test;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.ERROR_CUSTOMER_ARCHIVED;
import static org.assertj.core.api.Assertions.assertThat;

class CustomerArchivedExceptionTest {

    @Test
    void shouldUseCustomerArchivedMessage() {
        CustomerArchivedException exception = new CustomerArchivedException();

        assertThat(exception)
                .isInstanceOf(DomainException.class)
                .hasMessage(ERROR_CUSTOMER_ARCHIVED)
                .hasNoCause();
    }

    @Test
    void shouldKeepCauseWhenProvided() {
        IllegalStateException cause = new IllegalStateException("root cause");

        CustomerArchivedException exception = new CustomerArchivedException(cause);

        assertThat(exception)
                .isInstanceOf(DomainException.class)
                .hasMessage(ERROR_CUSTOMER_ARCHIVED)
                .hasCause(cause);
    }
}
