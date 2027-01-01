package com.algashop.ordering.infrastructure.persistence.provider;

import com.algashop.ordering.domain.model.entity.Order;
import com.algashop.ordering.domain.model.repository.Orders;
import com.algashop.ordering.domain.model.valueobject.id.OrderId;
import com.algashop.ordering.infrastructure.persistence.assembler.OrderPersistenceEntityAssembler;
import com.algashop.ordering.infrastructure.persistence.disassembler.OrderPersistenceEntityDisassembler;
import com.algashop.ordering.infrastructure.persistence.entity.OrderPersistenceEntity;
import com.algashop.ordering.infrastructure.persistence.repository.OrderPersistenceEntityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrdersPersistenceProvider implements Orders {

    private final OrderPersistenceEntityRepository persistenceRepository;

    @Override
    public Optional<Order> ofId(OrderId orderId) {
        return persistenceRepository.findById(orderId.toLong()).map(OrderPersistenceEntityDisassembler::toDomain);
    }

    @Override
    public boolean exists(OrderId orderId) {
        return persistenceRepository.existsById(orderId.toLong());
    }

    /** Merges into the stored entity, when there is one, to keep the properties the domain does not know about. */
    @Override
    @Transactional
    public void add(Order aggregateRoot) {
        OrderPersistenceEntity entity = persistenceRepository.findById(aggregateRoot.id().toLong())
                .map(existing -> OrderPersistenceEntityAssembler.merge(existing, aggregateRoot))
                .orElseGet(() -> OrderPersistenceEntityAssembler.fromDomain(aggregateRoot));
        persistenceRepository.save(entity);
    }

    @Override
    public long count() {
        return persistenceRepository.count();
    }
}
