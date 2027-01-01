package com.algashop.ordering.infrastructure.persistence.config;

import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class JpaAuditingConfigTest {

    private final JpaAuditingConfig config = new JpaAuditingConfig();

    @Test
    void shouldProvideProvisionalUser() {
        assertThat(config.auditorProvider().getCurrentAuditor()).contains(JpaAuditingConfig.PROVISIONAL_USER_ID);
    }

    @Test
    void shouldProvideCurrentDateTimeInUtc() {
        assertThat(config.auditingDateTimeProvider().getNow()).hasValueSatisfying(now -> {
            assertThat(now).isInstanceOf(OffsetDateTime.class);
            assertThat(((OffsetDateTime) now).getOffset()).isEqualTo(ZoneOffset.UTC);
        });
    }
}
