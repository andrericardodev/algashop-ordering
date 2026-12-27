package com.algashop.ordering.domain.model.entity;

import com.algashop.ordering.domain.model.valueobject.Address;
import com.algashop.ordering.domain.model.valueobject.BirthDate;
import com.algashop.ordering.domain.model.valueobject.id.CustomerId;
import com.algashop.ordering.domain.model.valueobject.Document;
import com.algashop.ordering.domain.model.valueobject.Email;
import com.algashop.ordering.domain.model.valueobject.FullName;
import com.algashop.ordering.domain.model.valueobject.LoyaltyPoints;
import com.algashop.ordering.domain.model.valueobject.Phone;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static com.algashop.ordering.domain.model.valueobject.AddressTestDataBuilder.validAddress;

public final class CustomerTestDataBuilder {

    public static final FullName FULL_NAME = new FullName("John", "Doe");
    public static final BirthDate BIRTH_DATE = new BirthDate(LocalDate.of(1991, 7, 5));
    public static final Email EMAIL = new Email("john.doe@gmail.com");
    public static final Phone PHONE = new Phone("478-256-2504");
    public static final Document DOCUMENT = new Document("255-08-0578");
    public static final Address ADDRESS = validAddress().build();
    public static final OffsetDateTime REGISTERED_AT = OffsetDateTime.of(2025, 1, 10, 12, 0, 0, 0, ZoneOffset.UTC);

    public static final FullName ANONYMOUS_FULL_NAME = new FullName("Anonymous", "Anonymous");
    public static final Phone ANONYMOUS_PHONE = new Phone("000-000-0000");
    public static final Document ANONYMOUS_DOCUMENT = new Document("000-00-0000");
    public static final Address ANONYMOUS_ADDRESS = validAddress().number("Anonymized").complement(null).build();

    private CustomerTestDataBuilder() {
    }

    public static Customer.BrandNewCustomerBuilder brandNewCustomer() {
        return Customer.brandNew()
                .fullName(FULL_NAME)
                .birthDate(BIRTH_DATE)
                .email(EMAIL)
                .phone(PHONE)
                .document(DOCUMENT)
                .promotionNotificationsAllowed(true)
                .address(ADDRESS);
    }

    /** Each call uses a new id; set it explicitly when the test depends on it. */
    public static Customer.ExistingCustomerBuilder existingCustomer() {
        return Customer.existing()
                .id(new CustomerId())
                .fullName(FULL_NAME)
                .birthDate(BIRTH_DATE)
                .email(EMAIL)
                .phone(PHONE)
                .document(DOCUMENT)
                .promotionNotificationsAllowed(true)
                .archived(false)
                .registeredAt(REGISTERED_AT)
                .loyaltyPoints(LoyaltyPoints.ZERO)
                .address(ADDRESS);
    }

    public static Customer.ExistingCustomerBuilder existingArchivedCustomer() {
        return existingCustomer()
                .fullName(ANONYMOUS_FULL_NAME)
                .birthDate(null)
                .email(new Email("archived@anonymous.com"))
                .phone(ANONYMOUS_PHONE)
                .document(ANONYMOUS_DOCUMENT)
                .promotionNotificationsAllowed(false)
                .archived(true)
                .archivedAt(REGISTERED_AT.plusDays(10))
                .address(ANONYMOUS_ADDRESS);
    }
}
