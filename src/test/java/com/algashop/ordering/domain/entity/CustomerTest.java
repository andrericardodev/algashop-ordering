package com.algashop.ordering.domain.entity;

import com.algashop.ordering.domain.exception.CustomerArchivedException;
import com.algashop.ordering.domain.valueobject.Address;
import com.algashop.ordering.domain.valueobject.id.CustomerId;
import com.algashop.ordering.domain.valueobject.Document;
import com.algashop.ordering.domain.valueobject.Email;
import com.algashop.ordering.domain.valueobject.FullName;
import com.algashop.ordering.domain.valueobject.LoyaltyPoints;
import com.algashop.ordering.domain.valueobject.Phone;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.OffsetDateTime;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

import static com.algashop.ordering.domain.entity.CustomerTestDataBuilder.*;
import static com.algashop.ordering.domain.exception.ErrorMessages.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.junit.jupiter.api.Named.named;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class CustomerTest {

    @Nested
    class Creation {

        @Test
        void shouldCreateBrandNewCustomerWithDefaults() {
            OffsetDateTime before = OffsetDateTime.now();

            Customer customer = brandNewCustomer().promotionNotificationsAllowed(false).build();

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
            Customer.BrandNewCustomerBuilder builder = brandNewCustomer().address(null);

            assertThatExceptionOfType(NullPointerException.class)
                    .isThrownBy(builder::build)
                    .withMessage(VALIDATION_ERROR_ADDRESS_IS_NULL);
        }

        @Test
        void shouldGenerateDifferentIdsForBrandNewCustomers() {
            assertThat(brandNewCustomer().build().id()).isNotEqualTo(brandNewCustomer().build().id());
        }

        @Test
        void shouldCreateExistingCustomerWithAllFields() {
            CustomerId id = new CustomerId();
            OffsetDateTime archivedAt = REGISTERED_AT.plusDays(10);
            LoyaltyPoints loyaltyPoints = new LoyaltyPoints(15);

            Customer customer = existingCustomer()
                    .id(id)
                    .archived(true)
                    .archivedAt(archivedAt)
                    .loyaltyPoints(loyaltyPoints)
                    .build();

            assertThat(customer.id()).isEqualTo(id);
            assertThat(customer.isPromotionNotificationsAllowed()).isTrue();
            assertThat(customer.isArchived()).isTrue();
            assertThat(customer.registeredAt()).isEqualTo(REGISTERED_AT);
            assertThat(customer.archivedAt()).isEqualTo(archivedAt);
            assertThat(customer.loyaltyPoints()).isEqualTo(loyaltyPoints);
        }

        @Test
        void shouldAcceptNullBirthDate() {
            Customer customer = brandNewCustomer().birthDate(null).build();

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
            Customer.ExistingCustomerBuilder builder = nullifier.apply(existingCustomer());

            assertThatExceptionOfType(NullPointerException.class)
                    .isThrownBy(builder::build)
                    .withMessage(expectedMessage);
        }
    }

    @Nested
    class PromotionNotifications {

        @Test
        void shouldEnablePromotionNotifications() {
            Customer customer = brandNewCustomer().promotionNotificationsAllowed(false).build();

            customer.enablePromotionNotifications();

            assertThat(customer.isPromotionNotificationsAllowed()).isTrue();
        }

        @Test
        void shouldDisablePromotionNotifications() {
            Customer customer = brandNewCustomer().build();

            customer.disablePromotionNotifications();

            assertThat(customer.isPromotionNotificationsAllowed()).isFalse();
        }
    }

    @Nested
    class ChangeName {

        @Test
        void shouldChangeName() {
            Customer customer = brandNewCustomer().build();
            FullName newName = new FullName("Jane", "Doe");

            customer.changeName(newName);

            assertThat(customer.fullName()).isEqualTo(newName);
        }

        @Test
        void shouldFailWhenNewNameIsNull() {
            Customer customer = brandNewCustomer().build();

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
            Customer customer = brandNewCustomer().build();
            Email newEmail = new Email("jane.doe@gmail.com");

            customer.changeEmail(newEmail);

            assertThat(customer.email()).isEqualTo(newEmail);
        }

        @Test
        void shouldFailWhenNewEmailIsNull() {
            Customer customer = brandNewCustomer().build();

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
            Customer customer = brandNewCustomer().build();
            Phone newPhone = new Phone("123-456-7890");

            customer.changePhone(newPhone);

            assertThat(customer.phone()).isEqualTo(newPhone);
        }

        @Test
        void shouldFailWhenNewPhoneIsNull() {
            Customer customer = brandNewCustomer().build();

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
            Customer customer = brandNewCustomer().build();
            Address newAddress = ADDRESS.toBuilder().street("Main Street").number("42").build();

            customer.changeAddress(newAddress);

            assertThat(customer.address()).isEqualTo(newAddress);
        }

        @Test
        void shouldFailWhenNewAddressIsNull() {
            Customer customer = brandNewCustomer().build();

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
            Customer customer = brandNewCustomer().build();

            customer.addLoyaltyPoints(new LoyaltyPoints(10));

            assertThat(customer.loyaltyPoints()).isEqualTo(new LoyaltyPoints(10));
        }

        @Test
        void shouldAccumulateLoyaltyPoints() {
            Customer customer = existingCustomer().loyaltyPoints(new LoyaltyPoints(15)).build();

            customer.addLoyaltyPoints(new LoyaltyPoints(10));
            customer.addLoyaltyPoints(new LoyaltyPoints(5));

            assertThat(customer.loyaltyPoints()).isEqualTo(new LoyaltyPoints(30));
        }

        @Test
        void shouldFailWhenLoyaltyPointsIsNull() {
            Customer customer = brandNewCustomer().build();

            assertThatExceptionOfType(NullPointerException.class)
                    .isThrownBy(() -> customer.addLoyaltyPoints(null))
                    .withMessage(VALIDATION_ERROR_LOYALTY_POINTS_IS_NULL);
            assertThat(customer.loyaltyPoints()).isEqualTo(LoyaltyPoints.ZERO);
        }

        @Test
        void shouldFailWhenAddingZeroLoyaltyPoints() {
            Customer customer = existingCustomer().loyaltyPoints(new LoyaltyPoints(15)).build();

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
            Customer customer = brandNewCustomer().build();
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
            Customer customer = brandNewCustomer().build();

            customer.archive();

            assertThat(customer.fullName()).isEqualTo(ANONYMOUS_FULL_NAME);
            assertThat(customer.birthDate()).isNull();
            assertThat(customer.phone()).isEqualTo(ANONYMOUS_PHONE);
            assertThat(customer.document()).isEqualTo(ANONYMOUS_DOCUMENT);
            assertThat(customer.email()).isNotEqualTo(EMAIL);
            assertThat(customer.email().value()).endsWith("@anonymous.com");
            assertThat(customer.isPromotionNotificationsAllowed()).isFalse();
            assertThat(customer.address()).isEqualTo(ANONYMOUS_ADDRESS);
        }

        @Test
        void shouldPreserveNonPersonalDataWhenArchived() {
            CustomerId id = new CustomerId();
            Customer customer = existingCustomer().id(id).loyaltyPoints(new LoyaltyPoints(15)).build();

            customer.archive();

            assertThat(customer.id()).isEqualTo(id);
            assertThat(customer.registeredAt()).isEqualTo(REGISTERED_AT);
            assertThat(customer.loyaltyPoints()).isEqualTo(new LoyaltyPoints(15));
        }
    }

    @Nested
    class ArchivedCustomerIsReadOnly {

        private Customer archivedCustomer() {
            Customer customer = brandNewCustomer().build();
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
            assertThat(customer.fullName()).isEqualTo(ANONYMOUS_FULL_NAME);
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
            Customer customer = existingArchivedCustomer().build();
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
            CustomerId id = new CustomerId();
            Customer a = existingCustomer().id(id).build();
            Customer b = existingCustomer()
                    .id(id)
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
            Customer a = existingCustomer().build();
            Customer b = existingCustomer().build();

            assertThat(a).isNotEqualTo(b);
        }

        @ParameterizedTest
        @NullSource
        @ValueSource(strings = "customer")
        void shouldNotBeEqualToNullOrOtherType(Object other) {
            assertThat(brandNewCustomer().build()).isNotEqualTo(other);
        }
    }
}
