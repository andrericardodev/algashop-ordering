package com.algashop.ordering.infrastructure.persistence.provider;

import com.algashop.ordering.domain.model.entity.Order;
import com.algashop.ordering.domain.model.repository.Orders;
import com.algashop.ordering.domain.model.valueobject.id.OrderId;
import com.algashop.ordering.infrastructure.persistence.assembler.OrderPersistenceEntityAssembler;
import com.algashop.ordering.infrastructure.persistence.disassembler.OrderPersistenceEntityDisassembler;
import com.algashop.ordering.infrastructure.persistence.repository.OrderPersistenceEntityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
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

    @Override
    public void add(Order aggregateRoot) {
        persistenceRepository.save(OrderPersistenceEntityAssembler.fromDomain(aggregateRoot));
    }

    @Override
    public long count() {
        return persistenceRepository.count();
    }
}
