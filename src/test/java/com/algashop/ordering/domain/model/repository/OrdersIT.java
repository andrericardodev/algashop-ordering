package com.algashop.ordering.domain.model.repository;

import com.algashop.ordering.domain.model.entity.Order;
import com.algashop.ordering.domain.model.entity.OrderStatus;
import com.algashop.ordering.domain.model.valueobject.Quantity;
import com.algashop.ordering.domain.model.valueobject.id.CustomerId;
import com.algashop.ordering.domain.model.valueobject.id.OrderId;
import com.algashop.ordering.infrastructure.persistence.config.JpaAuditingConfig;
import com.algashop.ordering.infrastructure.persistence.provider.CustomersPersistenceProvider;
import com.algashop.ordering.infrastructure.persistence.provider.OrdersPersistenceProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.time.OffsetDateTime;
import java.time.Year;
import java.util.List;

import static com.algashop.ordering.domain.model.entity.CustomerTestDataBuilder.existingCustomer;
import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.CUSTOMER_ID;
import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.completeDraft;
import static com.algashop.ordering.domain.model.entity.OrderTestDataBuilder.existingOrder;
import static com.algashop.ordering.domain.model.valueobject.ProductTestDataBuilder.cheapProduct;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

@DataJpaTest
@Import({OrdersPersistenceProvider.class, CustomersPersistenceProvider.class, JpaAuditingConfig.class})
class OrdersIT {

    @Autowired
    private Orders orders;

    @Autowired
    private Customers customers;

    @Autowired
    private TestEntityManager entityManager;

    @BeforeEach
    void addCustomerOfOrders() {
        customers.add(existingCustomer().id(CUSTOMER_ID).build());
        entityManager.clear();
    }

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
    void shouldRejectOrderOfUnknownCustomer() {
        Order order = Order.draft(new CustomerId());

        assertThatExceptionOfType(DataIntegrityViolationException.class).isThrownBy(() -> orders.add(order));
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
    void shouldAddChangeAndRemoveItemsOfOrderAlreadyAdded() {
        Order order = completeDraft();
        addAndClearContext(order);

        order.addItem(cheapProduct().build(), new Quantity(1));
        order.changeItemQuantity(order.items().getFirst().id(), new Quantity(5));
        addAndClearContext(order);
        assertThat(orders.ofId(order.id())).hasValueSatisfying(found -> assertSameState(found, order));

        order.removeItem(order.items().getFirst().id());
        addAndClearContext(order);
        assertThat(orders.ofId(order.id())).hasValueSatisfying(found -> {
            assertThat(found.items()).hasSize(1);
            assertSameState(found, order);
        });
    }

    @Test
    void shouldRejectStaleOrderAndKeepItemsAddedMeanwhile() {
        Order order = completeDraft();
        addAndClearContext(order);
        Order stale = orders.ofId(order.id()).orElseThrow();
        entityManager.clear();

        order.addItem(cheapProduct().build(), new Quantity(1));
        addAndClearContext(order);
        stale.changeItemQuantity(stale.items().getFirst().id(), new Quantity(5));

        assertThatExceptionOfType(ObjectOptimisticLockingFailureException.class)
                .isThrownBy(() -> orders.add(stale));
        entityManager.clear();
        assertThat(orders.ofId(order.id())).hasValueSatisfying(found -> assertSameState(found, order));
    }

    @Test
    void shouldUpdateVersionOfAddedOrder() {
        Order order = completeDraft();
        assertThat(order.version()).isNull();

        orders.add(order);
        Long firstVersion = order.version();
        assertThat(firstVersion).isNotNull();

        order.place();
        orders.add(order);
        assertThat(order.version()).isGreaterThan(firstVersion);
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
    void shouldListOrdersPlacedByCustomerInYear() {
        Order first = addOrderPlacedAt("2025-01-01T00:00:00Z", OrderStatus.PLACED, CUSTOMER_ID);
        Order last = addOrderPlacedAt("2025-12-31T23:59:59.999999Z", OrderStatus.PAID, CUSTOMER_ID);
        Order canceled = addOrderPlacedAt("2025-06-15T12:00:00Z", OrderStatus.CANCELED, CUSTOMER_ID);
        addOrderPlacedAt("2024-12-31T23:59:59.999999Z", OrderStatus.PLACED, CUSTOMER_ID);
        addOrderPlacedAt("2026-01-01T00:00:00Z", OrderStatus.PLACED, CUSTOMER_ID);
        addAndClearContext(completeDraft());
        CustomerId otherCustomerId = new CustomerId();
        customers.add(existingCustomer().id(otherCustomerId).build());
        Order ofOtherCustomer = addOrderPlacedAt("2025-06-15T12:00:00Z", OrderStatus.PLACED, otherCustomerId);

        List<Order> found = orders.placedByCustomerInYear(CUSTOMER_ID, Year.of(2025));

        assertThat(found).containsExactlyInAnyOrder(first, last, canceled);
        assertThat(found).allSatisfy(order -> assertThat(order.items()).hasSize(1));
        assertThat(orders.placedByCustomerInYear(otherCustomerId, Year.of(2025))).containsExactly(ofOtherCustomer);
        assertThat(orders.placedByCustomerInYear(CUSTOMER_ID, Year.of(2023))).isEmpty();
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

    private Order addOrderPlacedAt(String placedAt, OrderStatus status, CustomerId customerId) {
        Order order = existingOrder(status).id(new OrderId()).customerId(customerId)
                .placedAt(OffsetDateTime.parse(placedAt)).build();
        addAndClearContext(order);
        return order;
    }

    /** Clears the persistence context so the next read comes from the database, not from the first-level cache. */
    private void addAndClearContext(Order order) {
        orders.add(order);
        entityManager.flush();
        entityManager.clear();
    }

    private static void assertSameState(Order actual, Order expected) {
        assertThat(actual.id()).isEqualTo(expected.id());
        assertThat(actual.version()).isEqualTo(expected.version());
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
        // Items are equal by id, so their fields have to be compared one by one
        assertThat(actual.items()).usingRecursiveFieldByFieldElementComparatorIgnoringFields("orderId")
                .isEqualTo(expected.items());
        assertThat(actual.items()).allSatisfy(item -> assertThat(item.orderId()).isEqualTo(actual.id()));
    }
}
