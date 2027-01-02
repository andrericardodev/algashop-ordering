package com.algashop.ordering.infrastructure.persistence.entity;

import com.algashop.ordering.infrastructure.persistence.embeddable.AddressEmbeddable;

import java.time.LocalDate;
import java.util.UUID;

import static com.algashop.ordering.domain.model.entity.CustomerTestDataBuilder.REGISTERED_AT;

public final class CustomerPersistenceEntityTestDataBuilder {

    private CustomerPersistenceEntityTestDataBuilder() {
    }

    /** Same values as the customer of the domain's test data builder. Each call uses a new id. */
    public static CustomerPersistenceEntity.CustomerPersistenceEntityBuilder existingCustomer() {
        return CustomerPersistenceEntity.builder()
                .id(UUID.randomUUID())
                .firstName("John")
                .lastName("Doe")
                .birthDate(LocalDate.of(1991, 7, 5))
                .email("john.doe@gmail.com")
                .phone("478-256-2504")
                .document("255-08-0578")
                .promotionNotificationsAllowed(true)
                .archived(false)
                .registeredAt(REGISTERED_AT)
                .loyaltyPoints(0)
                .address(validAddress());
    }

    public static AddressEmbeddable validAddress() {
        return new AddressEmbeddable("Bourbon Street", "1134", "Apt. 114", "North Ville", "York",
                "South California", "12345");
    }
}
