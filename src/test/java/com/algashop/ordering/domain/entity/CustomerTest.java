package com.algashop.ordering.domain.entity;

import com.algashop.ordering.domain.exception.CustomerArchivedException;
import com.algashop.ordering.domain.valueobject.Address;
import com.algashop.ordering.domain.valueobject.BirthDate;
import com.algashop.ordering.domain.valueobject.CustomerId;
import com.algashop.ordering.domain.valueobject.Document;
import com.algashop.ordering.domain.valueobject.Email;
import com.algashop.ordering.domain.valueobject.FullName;
import com.algashop.ordering.domain.valueobject.LoyaltyPoints;
import com.algashop.ordering.domain.valueobject.Phone;
import com.algashop.ordering.domain.valueobject.ZipCode;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

import static com.algashop.ordering.domain.exception.ErrorMessages.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.junit.jupiter.api.Named.named;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class CustomerTest {

    private static final FullName FULL_NAME = new FullName("John", "Doe");
    private static final BirthDate BIRTH_DATE = new BirthDate(LocalDate.of(1991, 7, 5));
    private static final Email EMAIL = new Email("john.doe@gmail.com");
    private static final Phone PHONE = new Phone("478-256-2504");
    private static final Document DOCUMENT = new Document("255-08-0578");
    private static final FullName ANONYMOUS = new FullName("Anonymous", "Anonymous");
    private static final Phone ANONYMOUS_PHONE = new Phone("000-000-0000");
    private static final Address ADDRESS = Address.builder()
            .street("Bourbon Street")
            .number("1134")
            .complement("Apt. 114")
            .neighborhood("North Ville")
            .city("York")
            .state("South California")
            .zipCode(new ZipCode("12345"))
            .build();

    private final CustomerId id = new CustomerId();
    private final OffsetDateTime registeredAt = OffsetDateTime.now();

    private Customer.BrandNewCustomerBuilder brandNewCustomerBuilder() {
        return Customer.brandNew()
                .fullName(FULL_NAME)
                .birthDate(BIRTH_DATE)
                .email(EMAIL)
                .phone(PHONE)
                .document(DOCUMENT)
                .promotionNotificationsAllowed(true)
                .address(ADDRESS);
    }

    private Customer.ExistingCustomerBuilder existingCustomerBuilder() {
        return Customer.existing()
                .id(id)
                .fullName(FULL_NAME)
                .birthDate(BIRTH_DATE)
                .email(EMAIL)
                .phone(PHONE)
                .document(DOCUMENT)
                .promotionNotificationsAllowed(true)
                .archived(false)
                .registeredAt(registeredAt)
                .loyaltyPoints(LoyaltyPoints.ZERO)
                .address(ADDRESS);
    }

    private Customer newCustomer() {
        return brandNewCustomerBuilder().build();
    }

    private Customer existingCustomer(LoyaltyPoints loyaltyPoints) {
        return existingCustomerBuilder().loyaltyPoints(loyaltyPoints).build();
    }

    @Nested
    class Creation {

        @Test
        void shouldCreateBrandNewCustomerWithDefaults() {
            OffsetDateTime before = OffsetDateTime.now();

            Customer customer = brandNewCustomerBuilder().promotionNotificationsAllowed(false).build();

            assertThat(customer.id()).isNotNull();
            assertThat(customer.fullName()).isEqualTo(FULL_NAME);
            assertThat(customer.birthDate()).isEqualTo(BIRTH_DATE);
            assertThat(customer.email()).isEqualTo(EMAIL);
            assertThat(customer.phone()).isEqualTo(PHONE);
            assertThat(customer.document()).isEqualTo(DOCUMENT);
            assertThat(customer.isPromotionNotificationsAllowed()).isFalse();
            assertThat(customer.registeredAt())
                    .isAfterOrEqualTo(before)
                    .isBeforeOrEqualTo(OffsetDateTime.now());
            assertThat(customer.isArchived()).isFalse();
            assertThat(customer.archivedAt()).isNull();
            assertThat(customer.loyaltyPoints()).isEqualTo(LoyaltyPoints.ZERO);
            assertThat(customer.address()).isEqualTo(ADDRESS);
        }

        @Test
        void shouldFailWhenBrandNewCustomerAddressIsNull() {
            Customer.BrandNewCustomerBuilder builder = brandNewCustomerBuilder().address(null);

            assertThatExceptionOfType(NullPointerException.class)
                    .isThrownBy(builder::build)
                    .withMessage(VALIDATION_ERROR_ADDRESS_IS_NULL);
        }

        @Test
        void shouldGenerateDifferentIdsForBrandNewCustomers() {
            assertThat(newCustomer().id()).isNotEqualTo(newCustomer().id());
        }

        @Test
        void shouldCreateExistingCustomerWithAllFields() {
            OffsetDateTime archivedAt = registeredAt.plusDays(10);
            LoyaltyPoints loyaltyPoints = new LoyaltyPoints(15);

            Customer customer = existingCustomerBuilder()
                    .archived(true)
                    .archivedAt(archivedAt)
                    .loyaltyPoints(loyaltyPoints)
                    .build();

            assertThat(customer.id()).isEqualTo(id);
            assertThat(customer.isPromotionNotificationsAllowed()).isTrue();
            assertThat(customer.isArchived()).isTrue();
            assertThat(customer.registeredAt()).isEqualTo(registeredAt);
            assertThat(customer.archivedAt()).isEqualTo(archivedAt);
            assertThat(customer.loyaltyPoints()).isEqualTo(loyaltyPoints);
        }

        @Test
        void shouldAcceptNullBirthDate() {
            Customer customer = brandNewCustomerBuilder().birthDate(null).build();

            assertThat(customer.birthDate()).isNull();
        }

        static Stream<Arguments> requiredFieldsSetToNull() {
            return Stream.of(
                    nullField("id", b -> b.id(null), VALIDATION_ERROR_ID_IS_NULL),
                    nullField("fullName", b -> b.fullName(null), VALIDATION_ERROR_FULLNAME_IS_NULL),
                    nullField("email", b -> b.email(null), VALIDATION_ERROR_EMAIL_IS_NULL),
                    nullField("phone", b -> b.phone(null), VALIDATION_ERROR_PHONE_IS_NULL),
                    nullField("document", b -> b.document(null), VALIDATION_ERROR_DOCUMENT_IS_NULL),
                    nullField("archived", b -> b.archived(null), VALIDATION_ERROR_ARCHIVED_IS_NULL),
                    nullField("registeredAt", b -> b.registeredAt(null), VALIDATION_ERROR_REGISTERED_AT_IS_NULL),
                    nullField("loyaltyPoints", b -> b.loyaltyPoints(null), VALIDATION_ERROR_LOYALTY_POINTS_IS_NULL),
                    nullField("address", b -> b.address(null), VALIDATION_ERROR_ADDRESS_IS_NULL)
            );
        }

        private static Arguments nullField(String field, UnaryOperator<Customer.ExistingCustomerBuilder> nullifier,
                                           String expectedMessage) {
            return arguments(named(field, nullifier), expectedMessage);
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("requiredFieldsSetToNull")
        void shouldFailWhenRequiredFieldIsNull(UnaryOperator<Customer.ExistingCustomerBuilder> nullifier,
                                               String expectedMessage) {
            Customer.ExistingCustomerBuilder builder = nullifier.apply(existingCustomerBuilder());

            assertThatExceptionOfType(NullPointerException.class)
                    .isThrownBy(builder::build)
                    .withMessage(expectedMessage);
        }
    }

    @Nested
    class PromotionNotifications {

        @Test
        void shouldEnablePromotionNotifications() {
            Customer customer = brandNewCustomerBuilder().promotionNotificationsAllowed(false).build();

            customer.enablePromotionNotifications();

            assertThat(customer.isPromotionNotificationsAllowed()).isTrue();
        }

        @Test
        void shouldDisablePromotionNotifications() {
            Customer customer = newCustomer();

            customer.disablePromotionNotifications();

            assertThat(customer.isPromotionNotificationsAllowed()).isFalse();
        }
    }

    @Nested
    class ChangeName {

        @Test
        void shouldChangeName() {
            Customer customer = newCustomer();
            FullName newName = new FullName("Jane", "Doe");

            customer.changeName(newName);

            assertThat(customer.fullName()).isEqualTo(newName);
        }

        @Test
        void shouldFailWhenNewNameIsNull() {
            Customer customer = newCustomer();

            assertThatExceptionOfType(NullPointerException.class)
                    .isThrownBy(() -> customer.changeName(null))
                    .withMessage(VALIDATION_ERROR_FULLNAME_IS_NULL);
            assertThat(customer.fullName()).isEqualTo(FULL_NAME);
        }
    }

    @Nested
    class ChangeEmail {

        @Test
        void shouldChangeEmail() {
            Customer customer = newCustomer();
            Email newEmail = new Email("jane.doe@gmail.com");

            customer.changeEmail(newEmail);

            assertThat(customer.email()).isEqualTo(newEmail);
        }

        @Test
        void shouldFailWhenNewEmailIsNull() {
            Customer customer = newCustomer();

            assertThatExceptionOfType(NullPointerException.class)
                    .isThrownBy(() -> customer.changeEmail(null))
                    .withMessage(VALIDATION_ERROR_EMAIL_IS_NULL);
            assertThat(customer.email()).isEqualTo(EMAIL);
        }
    }

    @Nested
    class ChangePhone {

        @Test
        void shouldChangePhone() {
            Customer customer = newCustomer();
            Phone newPhone = new Phone("123-456-7890");

            customer.changePhone(newPhone);

            assertThat(customer.phone()).isEqualTo(newPhone);
        }

        @Test
        void shouldFailWhenNewPhoneIsNull() {
            Customer customer = newCustomer();

            assertThatExceptionOfType(NullPointerException.class)
                    .isThrownBy(() -> customer.changePhone(null))
                    .withMessage(VALIDATION_ERROR_PHONE_IS_NULL);
            assertThat(customer.phone()).isEqualTo(PHONE);
        }
    }

    @Nested
    class ChangeAddress {

        @Test
        void shouldChangeAddress() {
            Customer customer = newCustomer();
            Address newAddress = ADDRESS.toBuilder().street("Main Street").number("42").build();

            customer.changeAddress(newAddress);

            assertThat(customer.address()).isEqualTo(newAddress);
        }

        @Test
        void shouldFailWhenNewAddressIsNull() {
            Customer customer = newCustomer();

            assertThatExceptionOfType(NullPointerException.class)
                    .isThrownBy(() -> customer.changeAddress(null))
                    .withMessage(VALIDATION_ERROR_ADDRESS_IS_NULL);
            assertThat(customer.address()).isEqualTo(ADDRESS);
        }
    }

    @Nested
    class AddLoyaltyPoints {

        @Test
        void shouldAddLoyaltyPoints() {
            Customer customer = newCustomer();

            customer.addLoyaltyPoints(new LoyaltyPoints(10));

            assertThat(customer.loyaltyPoints()).isEqualTo(new LoyaltyPoints(10));
        }

        @Test
        void shouldAccumulateLoyaltyPoints() {
            Customer customer = existingCustomer(new LoyaltyPoints(15));

            customer.addLoyaltyPoints(new LoyaltyPoints(10));
            customer.addLoyaltyPoints(new LoyaltyPoints(5));

            assertThat(customer.loyaltyPoints()).isEqualTo(new LoyaltyPoints(30));
        }

        @Test
        void shouldFailWhenLoyaltyPointsIsNull() {
            Customer customer = newCustomer();

            assertThatExceptionOfType(NullPointerException.class)
                    .isThrownBy(() -> customer.addLoyaltyPoints(null))
                    .withMessage(VALIDATION_ERROR_LOYALTY_POINTS_IS_NULL);
            assertThat(customer.loyaltyPoints()).isEqualTo(LoyaltyPoints.ZERO);
        }

        @Test
        void shouldFailWhenAddingZeroLoyaltyPoints() {
            Customer customer = existingCustomer(new LoyaltyPoints(15));

            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy(() -> customer.addLoyaltyPoints(LoyaltyPoints.ZERO))
                    .withMessage(VALIDATION_ERROR_LOYALTY_POINTS_MUST_BE_POSITIVE);
            assertThat(customer.loyaltyPoints()).isEqualTo(new LoyaltyPoints(15));
        }
    }

    @Nested
    class Archive {

        @Test
        void shouldMarkCustomerAsArchived() {
            Customer customer = newCustomer();
            OffsetDateTime before = OffsetDateTime.now();

            customer.archive();

            assertThat(customer.isArchived()).isTrue();
            assertThat(customer.archivedAt())
                    .isNotNull()
                    .isAfterOrEqualTo(before)
                    .isBeforeOrEqualTo(OffsetDateTime.now());
        }

        @Test
        void shouldAnonymizePersonalDataWhenArchived() {
            Customer customer = newCustomer();

            customer.archive();

            assertThat(customer.fullName()).isEqualTo(ANONYMOUS);
            assertThat(customer.birthDate()).isNull();
            assertThat(customer.phone()).isEqualTo(ANONYMOUS_PHONE);
            assertThat(customer.document()).isEqualTo(new Document("000-00-0000"));
            assertThat(customer.email()).isNotEqualTo(EMAIL);
            assertThat(customer.email().value()).endsWith("@anonymous.com");
            assertThat(customer.isPromotionNotificationsAllowed()).isFalse();
            assertThat(customer.address()).isEqualTo(
                    ADDRESS.toBuilder().number("Anonymized").complement(null).build());
        }

        @Test
        void shouldPreserveNonPersonalDataWhenArchived() {
            Customer customer = existingCustomer(new LoyaltyPoints(15));

            customer.archive();

            assertThat(customer.id()).isEqualTo(id);
            assertThat(customer.registeredAt()).isEqualTo(registeredAt);
            assertThat(customer.loyaltyPoints()).isEqualTo(new LoyaltyPoints(15));
        }
    }

    @Nested
    class ArchivedCustomerIsReadOnly {

        private Customer archivedCustomer() {
            Customer customer = newCustomer();
            customer.archive();
            return customer;
        }

        @Test
        void shouldFailWhenArchivingAlreadyArchivedCustomer() {
            Customer customer = archivedCustomer();
            OffsetDateTime archivedAt = customer.archivedAt();
            Email email = customer.email();

            assertThatExceptionOfType(CustomerArchivedException.class)
                    .isThrownBy(customer::archive)
                    .withMessage(ERROR_CUSTOMER_ARCHIVED);
            assertThat(customer.archivedAt()).isEqualTo(archivedAt);
            assertThat(customer.email()).isEqualTo(email);
        }

        @Test
        void shouldFailWhenChangingNameOfArchivedCustomer() {
            Customer customer = archivedCustomer();
            FullName newName = new FullName("Jane", "Doe");

            assertThatExceptionOfType(CustomerArchivedException.class)
                    .isThrownBy(() -> customer.changeName(newName))
                    .withMessage(ERROR_CUSTOMER_ARCHIVED);
            assertThat(customer.fullName()).isEqualTo(ANONYMOUS);
        }

        @Test
        void shouldFailWhenChangingEmailOfArchivedCustomer() {
            Customer customer = archivedCustomer();
            Email email = customer.email();
            Email newEmail = new Email("jane.doe@gmail.com");

            assertThatExceptionOfType(CustomerArchivedException.class)
                    .isThrownBy(() -> customer.changeEmail(newEmail))
                    .withMessage(ERROR_CUSTOMER_ARCHIVED);
            assertThat(customer.email()).isEqualTo(email);
        }

        @Test
        void shouldFailWhenChangingPhoneOfArchivedCustomer() {
            Customer customer = archivedCustomer();
            Phone newPhone = new Phone("123-456-7890");

            assertThatExceptionOfType(CustomerArchivedException.class)
                    .isThrownBy(() -> customer.changePhone(newPhone))
                    .withMessage(ERROR_CUSTOMER_ARCHIVED);
            assertThat(customer.phone()).isEqualTo(ANONYMOUS_PHONE);
        }

        @Test
        void shouldFailWhenChangingAddressOfArchivedCustomer() {
            Customer customer = archivedCustomer();
            Address address = customer.address();

            assertThatExceptionOfType(CustomerArchivedException.class)
                    .isThrownBy(() -> customer.changeAddress(ADDRESS))
                    .withMessage(ERROR_CUSTOMER_ARCHIVED);
            assertThat(customer.address()).isEqualTo(address);
        }

        @Test
        void shouldFailWhenEnablingPromotionNotificationsOfArchivedCustomer() {
            Customer customer = archivedCustomer();

            assertThatExceptionOfType(CustomerArchivedException.class)
                    .isThrownBy(customer::enablePromotionNotifications)
                    .withMessage(ERROR_CUSTOMER_ARCHIVED);
            assertThat(customer.isPromotionNotificationsAllowed()).isFalse();
        }

        @Test
        void shouldFailWhenDisablingPromotionNotificationsOfArchivedCustomer() {
            Customer customer = archivedCustomer();

            assertThatExceptionOfType(CustomerArchivedException.class)
                    .isThrownBy(customer::disablePromotionNotifications)
                    .withMessage(ERROR_CUSTOMER_ARCHIVED);
        }

        @Test
        void shouldFailWhenAddingLoyaltyPointsToArchivedCustomer() {
            Customer customer = archivedCustomer();
            LoyaltyPoints points = new LoyaltyPoints(10);

            assertThatExceptionOfType(CustomerArchivedException.class)
                    .isThrownBy(() -> customer.addLoyaltyPoints(points))
                    .withMessage(ERROR_CUSTOMER_ARCHIVED);
            assertThat(customer.loyaltyPoints()).isEqualTo(LoyaltyPoints.ZERO);
        }

        @Test
        void shouldFailWhenModifyingCustomerLoadedAsArchived() {
            Customer customer = existingCustomerBuilder()
                    .archived(true)
                    .archivedAt(registeredAt.plusDays(1))
                    .build();
            FullName newName = new FullName("Jane", "Doe");

            assertThatExceptionOfType(CustomerArchivedException.class)
                    .isThrownBy(() -> customer.changeName(newName))
                    .withMessage(ERROR_CUSTOMER_ARCHIVED);
        }
    }

    @Nested
    class Equality {

        @Test
        void shouldBeEqualWhenIdsAreEqual() {
            Customer a = existingCustomerBuilder().build();
            Customer b = existingCustomerBuilder()
                    .fullName(new FullName("Other", "Name"))
                    .birthDate(null)
                    .email(new Email("other@gmail.com"))
                    .phone(new Phone("000"))
                    .document(new Document("111"))
                    .promotionNotificationsAllowed(false)
                    .build();

            assertThat(a)
                    .isEqualTo(b)
                    .hasSameHashCodeAs(b);
        }

        @Test
        void shouldNotBeEqualWhenIdsAreDifferent() {
            Customer a = existingCustomerBuilder().build();
            Customer b = existingCustomerBuilder().id(new CustomerId()).build();

            assertThat(a).isNotEqualTo(b);
        }

        @ParameterizedTest
        @NullSource
        @ValueSource(strings = "customer")
        void shouldNotBeEqualToNullOrOtherType(Object other) {
            assertThat(newCustomer()).isNotEqualTo(other);
        }
    }
}
