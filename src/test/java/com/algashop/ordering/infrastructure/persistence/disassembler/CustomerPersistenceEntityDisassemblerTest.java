package com.algashop.ordering.infrastructure.persistence.disassembler;

import com.algashop.ordering.domain.model.entity.Customer;
import com.algashop.ordering.domain.model.valueobject.LoyaltyPoints;
import com.algashop.ordering.domain.model.valueobject.id.CustomerId;
import com.algashop.ordering.infrastructure.persistence.entity.CustomerPersistenceEntity;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static com.algashop.ordering.domain.model.entity.CustomerTestDataBuilder.ADDRESS;
import static com.algashop.ordering.domain.model.entity.CustomerTestDataBuilder.BIRTH_DATE;
import static com.algashop.ordering.domain.model.entity.CustomerTestDataBuilder.DOCUMENT;
import static com.algashop.ordering.domain.model.entity.CustomerTestDataBuilder.EMAIL;
import static com.algashop.ordering.domain.model.entity.CustomerTestDataBuilder.FULL_NAME;
import static com.algashop.ordering.domain.model.entity.CustomerTestDataBuilder.PHONE;
import static com.algashop.ordering.domain.model.entity.CustomerTestDataBuilder.REGISTERED_AT;
import static com.algashop.ordering.domain.model.exception.ErrorMessages.VALIDATION_ERROR_ADDRESS_IS_NULL;
import static com.algashop.ordering.infrastructure.persistence.entity.CustomerPersistenceEntityTestDataBuilder.existingCustomer;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class CustomerPersistenceEntityDisassemblerTest {

    @Test
    void shouldConvertToDomain() {
        CustomerPersistenceEntity entity = existingCustomer().version(3L).loyaltyPoints(15).build();

        Customer customer = CustomerPersistenceEntityDisassembler.toDomain(entity);

        assertThat(customer.id()).isEqualTo(new CustomerId(entity.getId()));
        assertThat(customer.version()).isEqualTo(3L);
        assertThat(customer.fullName()).isEqualTo(FULL_NAME);
        assertThat(customer.birthDate()).isEqualTo(BIRTH_DATE);
        assertThat(customer.email()).isEqualTo(EMAIL);
        assertThat(customer.phone()).isEqualTo(PHONE);
        assertThat(customer.document()).isEqualTo(DOCUMENT);
        assertThat(customer.isPromotionNotificationsAllowed()).isTrue();
        assertThat(customer.isArchived()).isFalse();
        assertThat(customer.registeredAt()).isEqualTo(REGISTERED_AT);
        assertThat(customer.archivedAt()).isNull();
        assertThat(customer.loyaltyPoints()).isEqualTo(new LoyaltyPoints(15));
        assertThat(customer.address()).isEqualTo(ADDRESS);
    }

    @Test
    void shouldConvertArchivedCustomerWithoutBirthDate() {
        OffsetDateTime archivedAt = REGISTERED_AT.plusDays(10);

        Customer customer = CustomerPersistenceEntityDisassembler.toDomain(
                existingCustomer().birthDate(null).archived(true).archivedAt(archivedAt).build());

        assertThat(customer.birthDate()).isNull();
        assertThat(customer.isArchived()).isTrue();
        assertThat(customer.archivedAt()).isEqualTo(archivedAt);
    }

    @Test
    void shouldRejectCustomerWithoutAddress() {
        CustomerPersistenceEntity entity = existingCustomer().address(null).build();

        assertThatNullPointerException()
                .isThrownBy(() -> CustomerPersistenceEntityDisassembler.toDomain(entity))
                .withMessage(VALIDATION_ERROR_ADDRESS_IS_NULL);
    }
}
