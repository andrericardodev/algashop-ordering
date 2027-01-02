package com.algashop.ordering.infrastructure.persistence.assembler;

import com.algashop.ordering.domain.model.entity.Customer;
import com.algashop.ordering.domain.model.valueobject.LoyaltyPoints;
import com.algashop.ordering.infrastructure.persistence.entity.CustomerPersistenceEntity;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static com.algashop.ordering.domain.model.entity.CustomerTestDataBuilder.existingArchivedCustomer;
import static com.algashop.ordering.domain.model.entity.CustomerTestDataBuilder.existingCustomer;
import static com.algashop.ordering.infrastructure.persistence.entity.CustomerPersistenceEntityTestDataBuilder.validAddress;
import static org.assertj.core.api.Assertions.assertThat;

class CustomerPersistenceEntityAssemblerTest {

    @Test
    void shouldConvertFromDomain() {
        Customer customer = existingCustomer().version(3L).loyaltyPoints(new LoyaltyPoints(15)).build();

        CustomerPersistenceEntity entity = CustomerPersistenceEntityAssembler.fromDomain(customer);

        assertThat(entity.getId()).isEqualTo(customer.id().value());
        assertThat(entity.getVersion()).isEqualTo(3L);
        assertThat(entity.getFirstName()).isEqualTo("John");
        assertThat(entity.getLastName()).isEqualTo("Doe");
        assertThat(entity.getBirthDate()).isEqualTo(customer.birthDate().value());
        assertThat(entity.getEmail()).isEqualTo(customer.email().value());
        assertThat(entity.getPhone()).isEqualTo(customer.phone().value());
        assertThat(entity.getDocument()).isEqualTo(customer.document().value());
        assertThat(entity.getPromotionNotificationsAllowed()).isTrue();
        assertThat(entity.getArchived()).isFalse();
        assertThat(entity.getRegisteredAt()).isEqualTo(customer.registeredAt());
        assertThat(entity.getArchivedAt()).isNull();
        assertThat(entity.getLoyaltyPoints()).isEqualTo(15);
        assertThat(entity.getAddress()).isEqualTo(validAddress());
    }

    @Test
    void shouldMergeIntoGivenEntityAndKeepAuditFields() {
        UUID creator = UUID.randomUUID();
        CustomerPersistenceEntity entity = CustomerPersistenceEntityAssembler.fromDomain(existingCustomer().build());
        entity.setCreatedByUserId(creator);
        Customer archived = existingArchivedCustomer().build();

        CustomerPersistenceEntity merged = CustomerPersistenceEntityAssembler.merge(entity, archived);

        assertThat(merged).isSameAs(entity);
        assertThat(merged).usingRecursiveComparison().ignoringFields("createdByUserId")
                .isEqualTo(CustomerPersistenceEntityAssembler.fromDomain(archived));
        assertThat(merged.getCreatedByUserId()).isEqualTo(creator);
        assertThat(merged.getArchived()).isTrue();
        assertThat(merged.getArchivedAt()).isEqualTo(archived.archivedAt());
        assertThat(merged.getBirthDate()).isNull();
    }
}
