package com.algashop.ordering.infrastructure.persistence.repository;

import com.algashop.ordering.infrastructure.persistence.config.JpaAuditingConfig;
import com.algashop.ordering.infrastructure.persistence.embeddable.AddressEmbeddable;
import com.algashop.ordering.infrastructure.persistence.embeddable.BillingEmbeddable;
import com.algashop.ordering.infrastructure.persistence.embeddable.RecipientEmbeddable;
import com.algashop.ordering.infrastructure.persistence.embeddable.ShippingEmbeddable;
import com.algashop.ordering.infrastructure.persistence.entity.CustomerPersistenceEntity;
import com.algashop.ordering.infrastructure.persistence.entity.OrderPersistenceEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.domain.AuditorAware;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import static com.algashop.ordering.infrastructure.persistence.entity.CustomerPersistenceEntityTestDataBuilder.existingCustomer;
import static com.algashop.ordering.infrastructure.persistence.entity.OrderPersistenceEntityTestDataBuilder.existingOrder;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doReturn;

@DataJpaTest
@Import(JpaAuditingConfig.class)
class OrderPersistenceEntityRepositoryIT {

    @Autowired
    private OrderPersistenceEntityRepository orderPersistenceEntityRepository;

    @Autowired
    private CustomerPersistenceEntityRepository customerPersistenceEntityRepository;

    @Autowired
    private TestEntityManager entityManager;

    @MockitoBean
    private AuditorAware<UUID> auditorProvider;

    @MockitoBean
    private DateTimeProvider auditingDateTimeProvider;

    private CustomerPersistenceEntity customer;

    @BeforeEach
    void saveCustomer() {
        customer = customerPersistenceEntityRepository.saveAndFlush(existingCustomer().build());
    }

    @Test
    void shouldPersistAndFindOrder() {
        OrderPersistenceEntity entity = orderOfSavedCustomer().build();

        orderPersistenceEntityRepository.saveAndFlush(entity);

        assertThat(orderPersistenceEntityRepository.existsById(entity.getId())).isTrue();
        assertThat(orderPersistenceEntityRepository.findById(entity.getId())).hasValueSatisfying(saved -> {
            assertThat(saved.getCustomerId()).isEqualTo(entity.getCustomerId());
            assertThat(saved.getTotalAmount()).isEqualByComparingTo(entity.getTotalAmount());
            assertThat(saved.getTotalItems()).isEqualTo(entity.getTotalItems());
            assertThat(saved.getStatus()).isEqualTo(entity.getStatus());
            assertThat(saved.getPaymentMethod()).isEqualTo(entity.getPaymentMethod());
        });
    }

    @Test
    void shouldPersistBillingAndShippingInSeparateColumns() {
        BillingEmbeddable billing = BillingEmbeddable.builder()
                .recipient(new RecipientEmbeddable("Jane", "Doe", "255-08-0579", "478-256-2505"))
                .email("jane.doe@email.com")
                .address(new AddressEmbeddable("Bourbon Street", "1134", "Apt. 114", "North Ville", "York",
                        "South California", "12345"))
                .build();
        ShippingEmbeddable shipping = ShippingEmbeddable.builder()
                .recipient(new RecipientEmbeddable("John", "Smith", "255-08-0578", "478-256-2504"))
                .address(new AddressEmbeddable("Main Street", "20", null, "Downtown", "Springfield", "Oregon", "54321"))
                .cost(new BigDecimal("15.00"))
                .expectedDeliveryDate(LocalDate.of(2025, 1, 15))
                .build();

        OrderPersistenceEntity saved = saveAndReload(orderOfSavedCustomer().billing(billing).shipping(shipping).build());

        assertThat(saved.getBilling()).isEqualTo(billing);
        assertThat(saved.getShipping()).isEqualTo(shipping);
    }

    @Test
    void shouldCountOrders() {
        long countBefore = orderPersistenceEntityRepository.count();

        orderPersistenceEntityRepository.saveAndFlush(orderOfSavedCustomer().build());

        assertThat(orderPersistenceEntityRepository.count()).isEqualTo(countBefore + 1);
    }

    @Test
    void shouldFillAuditFieldsWhenCreating() {
        UUID creator = UUID.randomUUID();
        OffsetDateTime createdAt = OffsetDateTime.parse("2026-01-01T10:00:00Z");
        auditAs(creator, createdAt);

        OrderPersistenceEntity saved = saveAndReload(orderOfSavedCustomer().build());

        assertThat(saved.getCreatedByUserId()).isEqualTo(creator);
        assertThat(saved.getLastModifiedByUserId()).isEqualTo(creator);
        assertThat(saved.getLastModifiedAt()).isEqualTo(createdAt);
    }

    @Test
    void shouldKeepCreatorAndChangeLastModificationWhenUpdating() {
        UUID creator = UUID.randomUUID();
        UUID editor = UUID.randomUUID();
        OffsetDateTime createdAt = OffsetDateTime.parse("2026-01-01T10:00:00Z");
        OffsetDateTime editedAt = createdAt.plusDays(1);

        auditAs(creator, createdAt);
        OrderPersistenceEntity created = saveAndReload(orderOfSavedCustomer().build());

        auditAs(editor, editedAt);
        // A new instance without audit fields. Without the version it would be inserted instead of updated
        OrderPersistenceEntity updated = saveAndReload(
                orderOfSavedCustomer().status("PLACED").version(created.getVersion()).build());

        assertThat(updated.getStatus()).isEqualTo("PLACED");
        assertThat(updated.getCreatedByUserId()).isEqualTo(creator);
        assertThat(updated.getLastModifiedByUserId()).isEqualTo(editor);
        assertThat(updated.getLastModifiedAt()).isEqualTo(editedAt);
    }

    private OrderPersistenceEntity.OrderPersistenceEntityBuilder orderOfSavedCustomer() {
        return existingOrder().customer(customer);
    }

    private void auditAs(UUID userId, OffsetDateTime dateTime) {
        doReturn(Optional.of(userId)).when(auditorProvider).getCurrentAuditor();
        doReturn(Optional.of(dateTime)).when(auditingDateTimeProvider).getNow();
    }

    /** Clears the persistence context so the entity comes from the database, not from the first-level cache. */
    private OrderPersistenceEntity saveAndReload(OrderPersistenceEntity entity) {
        orderPersistenceEntityRepository.saveAndFlush(entity);
        entityManager.clear();
        return orderPersistenceEntityRepository.findById(entity.getId()).orElseThrow();
    }
}
