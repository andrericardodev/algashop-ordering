package com.algashop.ordering.infrastructure.persistence.provider;

import com.algashop.ordering.domain.model.entity.Order;
import com.algashop.ordering.domain.model.entity.OrderStatus;
import com.algashop.ordering.domain.model.valueobject.id.OrderId;
import com.algashop.ordering.infrastructure.persistence.config.JpaAuditingConfig;
import com.algashop.ordering.infrastructure.persistence.entity.OrderPersistenceEntity;
import com.algashop.ordering.infrastructure.persistence.repository.OrderPersistenceEntityRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.domain.AuditorAware;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.completeDraft;
import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.existingOrder;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doReturn;

/** Covers the persistence-only properties, which the domain does not expose. See OrdersIT for the repository contract. */
@DataJpaTest
@Import({OrdersPersistenceProvider.class, JpaAuditingConfig.class})
class OrdersPersistenceProviderIT {

    private static final UUID CREATOR = UUID.randomUUID();
    private static final UUID EDITOR = UUID.randomUUID();
    private static final OffsetDateTime CREATED_AT = OffsetDateTime.parse("2026-01-01T10:00:00Z");
    private static final OffsetDateTime EDITED_AT = CREATED_AT.plusDays(1);

    @Autowired
    private OrdersPersistenceProvider persistenceProvider;

    @Autowired
    private OrderPersistenceEntityRepository persistenceRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @MockitoBean
    private AuditorAware<UUID> auditorProvider;

    @MockitoBean
    private DateTimeProvider auditingDateTimeProvider;

    @Test
    void shouldFillAuditFieldsWhenAddingNewOrder() {
        Order order = completeDraft();

        addAs(CREATOR, CREATED_AT, order);
        entityManager.clear();

        assertAudit(findEntity(order), CREATOR, CREATOR, CREATED_AT);
    }

    @Test
    void shouldKeepCreatorWhenUpdatingOrder() {
        Order order = completeDraft();
        addAs(CREATOR, CREATED_AT, order);
        entityManager.clear();

        order.place();
        addAs(EDITOR, EDITED_AT, order);

        // Not cleared on purpose: the managed entity must be right too, not only the database row
        OrderPersistenceEntity managed = findEntity(order);
        assertThat(managed.getStatus()).isEqualTo("PLACED");
        assertAudit(managed, CREATOR, EDITOR, EDITED_AT);

        entityManager.clear();
        assertAudit(findEntity(order), CREATOR, EDITOR, EDITED_AT);
    }

    @Test
    void shouldNotChangeLastModificationWhenOrderHasNoChanges() {
        Order order = completeDraft();
        addAs(CREATOR, CREATED_AT, order);
        entityManager.clear();

        addAs(EDITOR, EDITED_AT, order);
        entityManager.clear();

        assertAudit(findEntity(order), CREATOR, CREATOR, CREATED_AT);
    }

    /** Runs outside the test transaction because the conflict only happens between transactions that commit. */
    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void shouldRejectUpdateWhenOrderWasChangedByAnotherTransaction() {
        Order order = existingOrder(OrderStatus.PLACED).id(new OrderId()).build();
        persistenceProvider.add(order);
        try {
            assertThatThrownBy(() -> inNewTransaction(() -> {
                Order stale = persistenceProvider.ofId(order.id()).orElseThrow();
                inNewTransaction(() -> {
                    Order current = persistenceProvider.ofId(order.id()).orElseThrow();
                    current.markAsPaid();
                    persistenceProvider.add(current);
                });
                stale.cancel();
                persistenceProvider.add(stale);
            })).isInstanceOf(ObjectOptimisticLockingFailureException.class);

            OrderPersistenceEntity saved = findEntity(order);
            assertThat(saved.getStatus()).isEqualTo("PAID");
            assertThat(saved.getCanceledAt()).isNull();
        } finally {
            persistenceRepository.deleteById(order.id().toLong());
        }
    }

    private void inNewTransaction(Runnable action) {
        TransactionTemplate template = new TransactionTemplate(transactionManager);
        template.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        template.executeWithoutResult(status -> action.run());
    }

    private void addAs(UUID userId, OffsetDateTime dateTime, Order order) {
        doReturn(Optional.of(userId)).when(auditorProvider).getCurrentAuditor();
        doReturn(Optional.of(dateTime)).when(auditingDateTimeProvider).getNow();
        persistenceProvider.add(order);
        entityManager.flush();
    }

    private OrderPersistenceEntity findEntity(Order order) {
        return persistenceRepository.findById(order.id().toLong()).orElseThrow();
    }

    private static void assertAudit(OrderPersistenceEntity entity, UUID createdBy, UUID lastModifiedBy,
                                    OffsetDateTime lastModifiedAt) {
        assertThat(entity.getCreatedByUserId()).isEqualTo(createdBy);
        assertThat(entity.getLastModifiedByUserId()).isEqualTo(lastModifiedBy);
        assertThat(entity.getLastModifiedAt()).isEqualTo(lastModifiedAt);
    }
}
