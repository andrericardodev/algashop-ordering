package com.algashop.ordering.infrastructure.persistence.provider;

import com.algashop.ordering.domain.model.entity.Order;
import com.algashop.ordering.domain.model.entity.OrderItem;
import com.algashop.ordering.domain.model.entity.OrderStatus;
import com.algashop.ordering.domain.model.valueobject.id.OrderId;
import com.algashop.ordering.infrastructure.persistence.config.JpaAuditingConfig;
import com.algashop.ordering.infrastructure.persistence.entity.OrderItemPersistenceEntity;
import com.algashop.ordering.infrastructure.persistence.entity.OrderPersistenceEntity;
import com.algashop.ordering.infrastructure.persistence.repository.OrderPersistenceEntityRepository;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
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
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.algashop.ordering.domain.model.entity.CustomerTestDataBuilder.existingCustomer;
import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.CUSTOMER_ID;
import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.brandNewItem;
import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.completeDraft;
import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.existingOrder;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doReturn;

/** Covers the persistence-only properties, which the domain does not expose. See OrdersIT for the repository contract. */
@DataJpaTest
@Import({OrdersPersistenceProvider.class, CustomersPersistenceProvider.class, JpaAuditingConfig.class})
class OrdersPersistenceProviderIT {

    private static final UUID CREATOR = UUID.randomUUID();
    private static final UUID EDITOR = UUID.randomUUID();
    private static final OffsetDateTime CREATED_AT = OffsetDateTime.parse("2026-01-01T10:00:00Z");
    private static final OffsetDateTime EDITED_AT = CREATED_AT.plusDays(1);

    @Autowired
    private OrdersPersistenceProvider persistenceProvider;

    @Autowired
    private CustomersPersistenceProvider customersPersistenceProvider;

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

    /** The customer may already be there, because the tests without a transaction do not roll it back. */
    @BeforeEach
    void addCustomerOfOrders() {
        if (!customersPersistenceProvider.exists(CUSTOMER_ID)) {
            customersPersistenceProvider.add(existingCustomer().id(CUSTOMER_ID).build());
        }
    }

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

    @Test
    void shouldNotLoadCustomerWhenReadingItsId() {
        Order order = completeDraft();
        addAs(CREATOR, CREATED_AT, order);
        entityManager.clear();

        OrderPersistenceEntity entity = findEntity(order);

        assertThat(entity.getCustomerId()).isEqualTo(CUSTOMER_ID.value());
        assertThat(Hibernate.isInitialized(entity.getCustomer())).isFalse();
    }

    @Test
    void shouldDeleteRowOfRemovedItem() {
        Order order = completeDraft();
        addAs(CREATOR, CREATED_AT, order);
        entityManager.clear();
        OrderItem item = order.items().getFirst();
        assertThat(entityManager.find(OrderItemPersistenceEntity.class, item.id().toLong())).isNotNull();

        order.removeItem(item.id());
        addAs(EDITOR, EDITED_AT, order);
        entityManager.clear();

        assertThat(entityManager.find(OrderItemPersistenceEntity.class, item.id().toLong())).isNull();
    }

    /** Runs outside the test transaction so that each {@code add} commits or rolls back on its own. */
    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void shouldNotPersistOrderWhenItsItemsCannotBePersisted() {
        OrderItem item = brandNewItem().build();
        Order order = existingOrder().id(new OrderId()).items(List.of(item)).build();
        Order orderWithDuplicatedItem = existingOrder().id(new OrderId()).items(List.of(item)).build();
        persistenceProvider.add(order);
        try {
            assertThatThrownBy(() -> persistenceProvider.add(orderWithDuplicatedItem))
                    .isInstanceOf(DataIntegrityViolationException.class);

            assertThat(persistenceProvider.exists(orderWithDuplicatedItem.id())).isFalse();
        } finally {
            persistenceRepository.deleteById(order.id().toLong());
        }
    }

    /** Runs outside the test transaction, which would hide a failure to load the lazy items. */
    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void shouldFindOrderWithItemsWhenCallerHasNoTransaction() {
        Order order = completeDraft();
        persistenceProvider.add(order);
        try {
            assertThat(persistenceProvider.ofId(order.id()))
                    .hasValueSatisfying(found -> assertThat(found.items()).isEqualTo(order.items()));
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
