package com.algashop.ordering.infrastructure.persistence.provider;

import com.algashop.ordering.domain.model.entity.Order;
import com.algashop.ordering.domain.model.repository.Orders;
import com.algashop.ordering.domain.model.valueobject.id.CustomerId;
import com.algashop.ordering.domain.model.valueobject.id.OrderId;
import com.algashop.ordering.infrastructure.persistence.assembler.OrderPersistenceEntityAssembler;
import com.algashop.ordering.infrastructure.persistence.disassembler.OrderPersistenceEntityDisassembler;
import com.algashop.ordering.infrastructure.persistence.entity.CustomerPersistenceEntity;
import com.algashop.ordering.infrastructure.persistence.entity.OrderPersistenceEntity;
import com.algashop.ordering.infrastructure.persistence.repository.CustomerPersistenceEntityRepository;
import com.algashop.ordering.infrastructure.persistence.repository.OrderPersistenceEntityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.time.OffsetDateTime;
import java.time.Year;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrdersPersistenceProvider implements Orders {

    private final OrderPersistenceEntityRepository persistenceRepository;
    private final CustomerPersistenceEntityRepository customerPersistenceRepository;

    @Override
    public Optional<Order> ofId(OrderId orderId) {
        return persistenceRepository.findById(orderId.toLong()).map(OrderPersistenceEntityDisassembler::toDomain);
    }

    @Override
    public List<Order> placedByCustomerInYear(CustomerId customerId, Year year) {
        OffsetDateTime start = year.atDay(1).atStartOfDay().atOffset(ZoneOffset.UTC);
        return persistenceRepository
                .findByCustomer_IdAndPlacedAtGreaterThanEqualAndPlacedAtLessThan(
                        customerId.value(), start, start.plusYears(1))
                .stream()
                .map(OrderPersistenceEntityDisassembler::toDomain)
                .toList();
    }

    @Override
    public boolean exists(OrderId orderId) {
        return persistenceRepository.existsById(orderId.toLong());
    }

    /** Merges into the stored entity, when there is one, to keep the properties the domain does not know about. */
    @Override
    @Transactional
    public void add(Order aggregateRoot) {
        // Only a reference, which does not query the customer. The foreign key rejects one that does not exist
        CustomerPersistenceEntity customer =
                customerPersistenceRepository.getReferenceById(aggregateRoot.customerId().value());
        OrderPersistenceEntity entity = persistenceRepository.findById(aggregateRoot.id().toLong())
                .map(existing -> mergeIfNotStale(existing, aggregateRoot, customer))
                .orElseGet(() -> OrderPersistenceEntityAssembler.fromDomain(aggregateRoot, customer));
        OrderPersistenceEntity saved = persistenceRepository.saveAndFlush(entity);
        updateVersion(aggregateRoot, saved.getVersion());
    }

    @Override
    public long count() {
        return persistenceRepository.count();
    }

    /** Hibernate only compares the version it has just read, so it misses orders loaded in an earlier transaction. */
    private static OrderPersistenceEntity mergeIfNotStale(OrderPersistenceEntity existing, Order order,
                                                          CustomerPersistenceEntity customer) {
        if (!Objects.equals(existing.getVersion(), order.version())) {
            throw new ObjectOptimisticLockingFailureException(OrderPersistenceEntity.class, existing.getId());
        }
        return OrderPersistenceEntityAssembler.merge(existing, order, customer);
    }

    /** Lets the same order be added again. Uses reflection because the domain must not expose a way to change it. */
    private static void updateVersion(Order order, Long version) {
        Field field = Objects.requireNonNull(ReflectionUtils.findField(Order.class, "version"));
        ReflectionUtils.makeAccessible(field);
        ReflectionUtils.setField(field, order, version);
    }
}
