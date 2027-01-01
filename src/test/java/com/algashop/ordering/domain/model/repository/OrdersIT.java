package com.algashop.ordering.domain.model.repository;

import com.algashop.ordering.domain.model.entity.Order;
import com.algashop.ordering.domain.model.entity.OrderStatus;
import com.algashop.ordering.domain.model.valueobject.id.OrderId;
import com.algashop.ordering.infrastructure.persistence.config.JpaAuditingConfig;
import com.algashop.ordering.infrastructure.persistence.provider.OrdersPersistenceProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.CUSTOMER_ID;
import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.completeDraft;
import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.existingOrder;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import({OrdersPersistenceProvider.class, JpaAuditingConfig.class})
class OrdersIT {

    @Autowired
    private Orders orders;

    @Autowired
    private TestEntityManager entityManager;

    @ParameterizedTest
    @EnumSource(OrderStatus.class)
    void shouldAddAndFindOrder(OrderStatus status) {
        Order order = existingOrder(status).build();

        addAndClearContext(order);

        assertThat(orders.ofId(order.id())).hasValueSatisfying(found -> assertSameState(found, order));
    }

    @Test
    void shouldAddAndFindEmptyDraft() {
        Order order = Order.draft(CUSTOMER_ID);

        addAndClearContext(order);

        assertThat(orders.ofId(order.id())).hasValueSatisfying(found -> assertSameState(found, order));
    }

    @Test
    void shouldUpdateOrderAlreadyAdded() {
        Order order = completeDraft();
        addAndClearContext(order);
        long countBefore = orders.count();

        order.place();
        addAndClearContext(order);

        assertThat(orders.ofId(order.id())).hasValueSatisfying(found -> {
            assertThat(found.isPlaced()).isTrue();
            assertThat(found.placedAt()).isNotNull();
        });
        assertThat(orders.count()).isEqualTo(countBefore);
    }

    @Test
    void shouldFindOnlyOrderWithGivenId() {
        Order order = Order.draft(CUSTOMER_ID);
        Order otherOrder = Order.draft(CUSTOMER_ID);
        addAndClearContext(order);
        addAndClearContext(otherOrder);

        assertThat(orders.ofId(order.id())).contains(order);
        assertThat(orders.ofId(otherOrder.id())).contains(otherOrder);
        assertThat(orders.ofId(new OrderId())).isEmpty();
    }

    @Test
    void shouldCheckIfOrderExists() {
        Order order = Order.draft(CUSTOMER_ID);
        assertThat(orders.exists(order.id())).isFalse();

        addAndClearContext(order);

        assertThat(orders.exists(order.id())).isTrue();
        assertThat(orders.exists(new OrderId())).isFalse();
    }

    @Test
    void shouldCountOrders() {
        long countBefore = orders.count();

        addAndClearContext(Order.draft(CUSTOMER_ID));
        addAndClearContext(Order.draft(CUSTOMER_ID));

        assertThat(orders.count()).isEqualTo(countBefore + 2);
    }

    /** Clears the persistence context so the next read comes from the database, not from the first-level cache. */
    private void addAndClearContext(Order order) {
        orders.add(order);
        entityManager.flush();
        entityManager.clear();
    }

    private static void assertSameState(Order actual, Order expected) {
        assertThat(actual.id()).isEqualTo(expected.id());
        assertThat(actual.customerId()).isEqualTo(expected.customerId());
        assertThat(actual.totalAmount()).isEqualTo(expected.totalAmount());
        assertThat(actual.totalItems()).isEqualTo(expected.totalItems());
        assertThat(actual.status()).isEqualTo(expected.status());
        assertThat(actual.paymentMethod()).isEqualTo(expected.paymentMethod());
        assertThat(actual.placedAt()).isEqualTo(expected.placedAt());
        assertThat(actual.paidAt()).isEqualTo(expected.paidAt());
        assertThat(actual.readyAt()).isEqualTo(expected.readyAt());
        assertThat(actual.canceledAt()).isEqualTo(expected.canceledAt());
        assertThat(actual.billing()).isEqualTo(expected.billing());
        assertThat(actual.shipping()).isEqualTo(expected.shipping());
    }
}
