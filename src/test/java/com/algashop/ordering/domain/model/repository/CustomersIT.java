package com.algashop.ordering.domain.model.repository;

import com.algashop.ordering.domain.model.entity.Customer;
import com.algashop.ordering.domain.model.valueobject.Email;
import com.algashop.ordering.domain.model.valueobject.FullName;
import com.algashop.ordering.domain.model.valueobject.LoyaltyPoints;
import com.algashop.ordering.domain.model.valueobject.id.CustomerId;
import com.algashop.ordering.infrastructure.persistence.config.JpaAuditingConfig;
import com.algashop.ordering.infrastructure.persistence.provider.CustomersPersistenceProvider;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import static com.algashop.ordering.domain.model.entity.CustomerTestDataBuilder.brandNewCustomer;
import static com.algashop.ordering.domain.model.entity.CustomerTestDataBuilder.existingArchivedCustomer;
import static com.algashop.ordering.domain.model.entity.CustomerTestDataBuilder.existingCustomer;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

@DataJpaTest
@Import({CustomersPersistenceProvider.class, JpaAuditingConfig.class})
class CustomersIT {

    @Autowired
    private Customers customers;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void shouldAddAndFindCustomer() {
        Customer customer = existingCustomer().loyaltyPoints(new LoyaltyPoints(15)).build();

        addAndClearContext(customer);

        assertThat(customers.ofId(customer.id())).hasValueSatisfying(found -> assertSameState(found, customer));
    }

    @Test
    void shouldAddAndFindArchivedCustomer() {
        Customer customer = existingArchivedCustomer().build();

        addAndClearContext(customer);

        assertThat(customers.ofId(customer.id())).hasValueSatisfying(found -> assertSameState(found, customer));
    }

    @Test
    void shouldUpdateCustomerAlreadyAdded() {
        Customer customer = existingCustomer().build();
        addAndClearContext(customer);
        long countBefore = customers.count();

        customer.changeName(new FullName("Jane", "Smith"));
        addAndClearContext(customer);

        assertThat(customers.ofId(customer.id())).hasValueSatisfying(found -> assertSameState(found, customer));
        assertThat(customers.count()).isEqualTo(countBefore);
    }

    @Test
    void shouldRejectStaleCustomer() {
        Customer customer = existingCustomer().build();
        addAndClearContext(customer);
        Customer stale = customers.ofId(customer.id()).orElseThrow();
        entityManager.clear();

        customer.changeName(new FullName("Jane", "Smith"));
        addAndClearContext(customer);
        stale.archive();

        assertThatExceptionOfType(ObjectOptimisticLockingFailureException.class)
                .isThrownBy(() -> customers.add(stale));
        entityManager.clear();
        assertThat(customers.ofId(customer.id())).hasValueSatisfying(found -> assertSameState(found, customer));
    }

    @Test
    void shouldUpdateVersionOfAddedCustomer() {
        Customer customer = brandNewCustomer().build();
        assertThat(customer.version()).isNull();

        customers.add(customer);
        Long firstVersion = customer.version();
        assertThat(firstVersion).isNotNull();

        customer.archive();
        customers.add(customer);
        assertThat(customer.version()).isGreaterThan(firstVersion);
    }

    @Test
    void shouldFindOnlyCustomerWithGivenId() {
        Customer customer = brandNewCustomer().build();
        Customer otherCustomer = brandNewCustomer().build();
        addAndClearContext(customer);
        addAndClearContext(otherCustomer);

        assertThat(customers.ofId(customer.id())).contains(customer);
        assertThat(customers.ofId(otherCustomer.id())).contains(otherCustomer);
        assertThat(customers.ofId(new CustomerId())).isEmpty();
    }

    @Test
    void shouldFindOnlyCustomerWithGivenEmail() {
        Customer customer = existingCustomer().email(new Email("jane.smith@email.com")).build();
        Customer otherCustomer = existingCustomer().email(new Email("mary.jones@email.com")).build();
        addAndClearContext(customer);
        addAndClearContext(otherCustomer);

        assertThat(customers.ofEmail(customer.email()))
                .hasValueSatisfying(found -> assertSameState(found, customer));
        assertThat(customers.ofEmail(new Email("unknown@email.com"))).isEmpty();
    }

    @Test
    void shouldCheckIfCustomerExists() {
        Customer customer = brandNewCustomer().build();
        assertThat(customers.exists(customer.id())).isFalse();

        addAndClearContext(customer);

        assertThat(customers.exists(customer.id())).isTrue();
        assertThat(customers.exists(new CustomerId())).isFalse();
    }

    @Test
    void shouldCountCustomers() {
        long countBefore = customers.count();

        addAndClearContext(brandNewCustomer().build());
        addAndClearContext(brandNewCustomer().build());

        assertThat(customers.count()).isEqualTo(countBefore + 2);
    }

    /** Clears the persistence context so the next read comes from the database, not from the first-level cache. */
    private void addAndClearContext(Customer customer) {
        customers.add(customer);
        entityManager.flush();
        entityManager.clear();
    }

    /** Customers are equal by id, so their fields have to be compared one by one. */
    private static void assertSameState(Customer actual, Customer expected) {
        assertThat(actual.id()).isEqualTo(expected.id());
        assertThat(actual.version()).isEqualTo(expected.version());
        assertThat(actual.fullName()).isEqualTo(expected.fullName());
        assertThat(actual.birthDate()).isEqualTo(expected.birthDate());
        assertThat(actual.email()).isEqualTo(expected.email());
        assertThat(actual.phone()).isEqualTo(expected.phone());
        assertThat(actual.document()).isEqualTo(expected.document());
        assertThat(actual.isPromotionNotificationsAllowed()).isEqualTo(expected.isPromotionNotificationsAllowed());
        assertThat(actual.isArchived()).isEqualTo(expected.isArchived());
        assertThat(actual.registeredAt()).isEqualTo(expected.registeredAt());
        assertThat(actual.archivedAt()).isEqualTo(expected.archivedAt());
        assertThat(actual.loyaltyPoints()).isEqualTo(expected.loyaltyPoints());
        assertThat(actual.address()).isEqualTo(expected.address());
    }
}
