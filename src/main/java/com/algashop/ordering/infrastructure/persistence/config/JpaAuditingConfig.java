package com.algashop.ordering.infrastructure.persistence.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider", dateTimeProviderRef = "auditingDateTimeProvider")
public class JpaAuditingConfig {

    public static final UUID PROVISIONAL_USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    // TODO: return the authenticated user's id once the service has authentication
    @Bean
    public AuditorAware<UUID> auditorProvider() {
        return () -> Optional.of(PROVISIONAL_USER_ID);
    }

    /** The default provider returns LocalDateTime, which cannot be converted to the entities' OffsetDateTime. */
    @Bean
    public DateTimeProvider auditingDateTimeProvider() {
        return () -> Optional.of(OffsetDateTime.now(ZoneOffset.UTC));
    }
}
