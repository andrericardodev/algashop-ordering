package com.algashop.ordering.infrastructure.persistence.repository;

import com.algashop.ordering.infrastructure.persistence.entity.OrderPersistenceEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static com.algashop.ordering.infrastructure.persistence.entity.OrderPersistenceEntityTestDataBuilder.existingOrder;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class OrderPersistenceEntityRepositoryIT {

    @Autowired
    private OrderPersistenceEntityRepository orderPersistenceEntityRepository;

    @Test
    void shouldPersistAndFindOrder() {
        OrderPersistenceEntity entity = existingOrder().build();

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
    void shouldCountOrders() {
        long countBefore = orderPersistenceEntityRepository.count();

        orderPersistenceEntityRepository.saveAndFlush(existingOrder().build());

        assertThat(orderPersistenceEntityRepository.count()).isEqualTo(countBefore + 1);
    }
}
