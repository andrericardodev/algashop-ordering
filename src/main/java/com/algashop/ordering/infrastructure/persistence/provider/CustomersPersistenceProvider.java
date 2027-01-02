package com.algashop.ordering.infrastructure.persistence.provider;

import com.algashop.ordering.domain.model.entity.Customer;
import com.algashop.ordering.domain.model.repository.Customers;
import com.algashop.ordering.domain.model.valueobject.Email;
import com.algashop.ordering.domain.model.valueobject.id.CustomerId;
import com.algashop.ordering.infrastructure.persistence.assembler.CustomerPersistenceEntityAssembler;
import com.algashop.ordering.infrastructure.persistence.disassembler.CustomerPersistenceEntityDisassembler;
import com.algashop.ordering.infrastructure.persistence.entity.CustomerPersistenceEntity;
import com.algashop.ordering.infrastructure.persistence.repository.CustomerPersistenceEntityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.util.Objects;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomersPersistenceProvider implements Customers {

    private final CustomerPersistenceEntityRepository persistenceRepository;

    @Override
    public Optional<Customer> ofId(CustomerId customerId) {
        return persistenceRepository.findById(customerId.value()).map(CustomerPersistenceEntityDisassembler::toDomain);
    }

    @Override
    public Optional<Customer> ofEmail(Email email) {
        return persistenceRepository.findByEmail(email.value()).map(CustomerPersistenceEntityDisassembler::toDomain);
    }

    @Override
    public boolean exists(CustomerId customerId) {
        return persistenceRepository.existsById(customerId.value());
    }

    /** Merges into the stored entity, when there is one, to keep the properties the domain does not know about. */
    @Override
    @Transactional
    public void add(Customer aggregateRoot) {
        CustomerPersistenceEntity entity = persistenceRepository.findById(aggregateRoot.id().value())
                .map(existing -> mergeIfNotStale(existing, aggregateRoot))
                .orElseGet(() -> CustomerPersistenceEntityAssembler.fromDomain(aggregateRoot));
        CustomerPersistenceEntity saved = persistenceRepository.saveAndFlush(entity);
        updateVersion(aggregateRoot, saved.getVersion());
    }

    @Override
    public long count() {
        return persistenceRepository.count();
    }

    /** Hibernate only compares the version it has just read, so it misses customers loaded in an earlier transaction. */
    private static CustomerPersistenceEntity mergeIfNotStale(CustomerPersistenceEntity existing, Customer customer) {
        if (!Objects.equals(existing.getVersion(), customer.version())) {
            throw new ObjectOptimisticLockingFailureException(CustomerPersistenceEntity.class, existing.getId());
        }
        return CustomerPersistenceEntityAssembler.merge(existing, customer);
    }

    /** Lets the same customer be added again. Uses reflection because the domain must not expose a way to change it. */
    private static void updateVersion(Customer customer, Long version) {
        Field field = Objects.requireNonNull(ReflectionUtils.findField(Customer.class, "version"));
        ReflectionUtils.makeAccessible(field);
        ReflectionUtils.setField(field, customer, version);
    }
}
