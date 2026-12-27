package com.algashop.ordering.infrastructure.persistence.repository;

import com.algashop.ordering.domain.model.utility.IdGenerator;
import com.algashop.ordering.infrastructure.persistence.entity.OrderPersistenceEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class OrderPersistenceEntityRepositoryIT {

    @Autowired
    private OrderPersistenceEntityRepository orderPersistenceEntityRepository;

    @Test
    void shouldPersistAndFindOrder() {
        long orderId = IdGenerator.generateTSID().toLong();
        OrderPersistenceEntity entity = OrderPersistenceEntity.builder()
                .id(orderId)
                .customerId(IdGenerator.generateTimeBasedUUID())
                .totalAmount(new BigDecimal("1000.00"))
                .totalItems(2)
                .status("DRAFT")
                .paymentMethod("GATEWAY_BALANCE")
                .placedAt(OffsetDateTime.now())
                .build();

        orderPersistenceEntityRepository.saveAndFlush(entity);

        assertThat(orderPersistenceEntityRepository.existsById(orderId)).isTrue();
        assertThat(orderPersistenceEntityRepository.findById(orderId)).hasValueSatisfying(saved -> {
            assertThat(saved.getCustomerId()).isEqualTo(entity.getCustomerId());
            assertThat(saved.getTotalAmount()).isEqualByComparingTo(entity.getTotalAmount());
            assertThat(saved.getTotalItems()).isEqualTo(2);
            assertThat(saved.getStatus()).isEqualTo("DRAFT");
            assertThat(saved.getPaymentMethod()).isEqualTo("GATEWAY_BALANCE");
        });
    }

    @Test
    void shouldCountOrders() {
        long countBefore = orderPersistenceEntityRepository.count();

        orderPersistenceEntityRepository.saveAndFlush(OrderPersistenceEntity.builder()
                .id(IdGenerator.generateTSID().toLong())
                .customerId(IdGenerator.generateTimeBasedUUID())
                .totalAmount(BigDecimal.ZERO)
                .totalItems(0)
                .status("DRAFT")
                .build());

        assertThat(orderPersistenceEntityRepository.count()).isEqualTo(countBefore + 1);
    }
}
