package com.algashop.ordering.infrastructure.persistence.provider;

import com.algashop.ordering.domain.model.entity.Customer;
import com.algashop.ordering.infrastructure.persistence.config.JpaAuditingConfig;
import com.algashop.ordering.infrastructure.persistence.entity.CustomerPersistenceEntity;
import com.algashop.ordering.infrastructure.persistence.repository.CustomerPersistenceEntityRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.domain.AuditorAware;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import static com.algashop.ordering.domain.model.entity.CustomerTestDataBuilder.brandNewCustomer;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doReturn;

/** Covers the audit properties, which the domain does not expose. See CustomersIT for the repository contract. */
@DataJpaTest
@Import({CustomersPersistenceProvider.class, JpaAuditingConfig.class})
class CustomersPersistenceProviderIT {

    private static final UUID CREATOR = UUID.randomUUID();
    private static final UUID EDITOR = UUID.randomUUID();
    private static final OffsetDateTime CREATED_AT = OffsetDateTime.parse("2026-01-01T10:00:00Z");
    private static final OffsetDateTime EDITED_AT = CREATED_AT.plusDays(1);

    @Autowired
    private CustomersPersistenceProvider persistenceProvider;

    @Autowired
    private CustomerPersistenceEntityRepository persistenceRepository;

    @Autowired
    private TestEntityManager entityManager;

    @MockitoBean
    private AuditorAware<UUID> auditorProvider;

    @MockitoBean
    private DateTimeProvider auditingDateTimeProvider;

    @Test
    void shouldFillAuditFieldsAndKeepCreatorWhenUpdating() {
        Customer customer = brandNewCustomer().build();
        addAs(CREATOR, CREATED_AT, customer);
        assertAudit(customer, CREATOR, CREATED_AT);

        customer.archive();
        addAs(EDITOR, EDITED_AT, customer);
        assertAudit(customer, EDITOR, EDITED_AT);
    }

    private void addAs(UUID userId, OffsetDateTime dateTime, Customer customer) {
        doReturn(Optional.of(userId)).when(auditorProvider).getCurrentAuditor();
        doReturn(Optional.of(dateTime)).when(auditingDateTimeProvider).getNow();
        persistenceProvider.add(customer);
        entityManager.clear();
    }

    private void assertAudit(Customer customer, UUID lastModifiedBy, OffsetDateTime lastModifiedAt) {
        CustomerPersistenceEntity entity = persistenceRepository.findById(customer.id().value()).orElseThrow();
        assertThat(entity.getCreatedByUserId()).isEqualTo(CREATOR);
        assertThat(entity.getLastModifiedByUserId()).isEqualTo(lastModifiedBy);
        assertThat(entity.getLastModifiedAt()).isEqualTo(lastModifiedAt);
    }
}
