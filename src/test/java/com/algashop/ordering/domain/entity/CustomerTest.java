package com.algashop.ordering.domain.entity;

import com.algashop.ordering.domain.exception.CustomerArchivedException;
import com.algashop.ordering.domain.utility.IdGenerator;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

import static com.algashop.ordering.domain.exception.ErrorMessages.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNoException;

class CustomerTest {

    private static final String FULL_NAME = "John Doe";
    private static final LocalDate BIRTH_DATE = LocalDate.of(1991, 7, 5);
    private static final String EMAIL = "john.doe@gmail.com";
    private static final String PHONE = "478-256-2504";
    private static final String DOCUMENT = "255-08-0578";

    private final UUID id = IdGenerator.generateTimeBasedUUID();
    private final OffsetDateTime registeredAt = OffsetDateTime.now();

    private Customer newCustomer() {
        return new Customer(id, FULL_NAME, BIRTH_DATE, EMAIL, PHONE, DOCUMENT,
                true, registeredAt);
    }

    @Nested
    class Creation {

        @Test
        void shouldCreateNewCustomerWithDefaults() {
            Customer customer = new Customer(id, FULL_NAME, BIRTH_DATE, EMAIL, PHONE, DOCUMENT, false, registeredAt);

            assertThat(customer.id()).isEqualTo(id);
            assertThat(customer.fullName()).isEqualTo(FULL_NAME);
            assertThat(customer.birthDate()).isEqualTo(BIRTH_DATE);
            assertThat(customer.email()).isEqualTo(EMAIL);
            assertThat(customer.phone()).isEqualTo(PHONE);
            assertThat(customer.document()).isEqualTo(DOCUMENT);
            assertThat(customer.isPromotionNotificationsAllowed()).isFalse();
            assertThat(customer.registeredAt()).isEqualTo(registeredAt);
            assertThat(customer.isArchived()).isFalse();
            assertThat(customer.archivedAt()).isNull();
            assertThat(customer.loyaltyPoints()).isZero();
        }

        @Test
        void shouldCreateCustomerWithAllFields() {
            OffsetDateTime archivedAt = registeredAt.plusDays(10);

            Customer customer = new Customer(id, FULL_NAME, BIRTH_DATE, EMAIL, PHONE, DOCUMENT,
                    true, true, registeredAt, archivedAt, 15);

            assertThat(customer.id()).isEqualTo(id);
            assertThat(customer.isPromotionNotificationsAllowed()).isTrue();
            assertThat(customer.isArchived()).isTrue();
            assertThat(customer.registeredAt()).isEqualTo(registeredAt);
            assertThat(customer.archivedAt()).isEqualTo(archivedAt);
            assertThat(customer.loyaltyPoints()).isEqualTo(15);
        }

        @Test
        void shouldAcceptNullBirthDate() {
            Customer customer = new Customer(id, FULL_NAME, null, EMAIL, PHONE,
                    DOCUMENT, true, registeredAt);

            assertThat(customer.birthDate()).isNull();
        }

        @Test
        void shouldAcceptBirthDateToday() {
            LocalDate today = LocalDate.now();

            assertThatNoException().isThrownBy(() -> new Customer(id, FULL_NAME,
                    today, EMAIL, PHONE, DOCUMENT, true, registeredAt));
        }

        @Test
        void shouldFailWhenIdIsNull() {
            assertThatExceptionOfType(NullPointerException.class)
                    .isThrownBy(() -> new Customer(null, FULL_NAME, BIRTH_DATE, EMAIL, PHONE, DOCUMENT,
                            true, registeredAt))
                    .withMessage(VALIDATION_ERROR_ID_IS_NULL);
        }

        @Test
        void shouldFailWhenFullNameIsNull() {
            assertThatExceptionOfType(NullPointerException.class)
                    .isThrownBy(() -> new Customer(id, null, BIRTH_DATE, EMAIL,
                            PHONE, DOCUMENT, true, registeredAt))
                    .withMessage(VALIDATION_ERROR_FULLNAME_IS_NULL);
        }

        @ParameterizedTest
        @ValueSource(strings = {"", " ", "   \t"})
        void shouldFailWhenFullNameIsBlank(String fullName) {
            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy(() -> new Customer(id, fullName, BIRTH_DATE, EMAIL,
                            PHONE, DOCUMENT, true, registeredAt))
                    .withMessage(VALIDATION_ERROR_FULLNAME_IS_BLANK);
        }

        @Test
        void shouldFailWhenBirthDateIsInTheFuture() {
            LocalDate tomorrow = LocalDate.now().plusDays(1);

            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy(() -> new Customer(id, FULL_NAME,
                            tomorrow, EMAIL, PHONE, DOCUMENT, true, registeredAt))
                    .withMessage(VALIDATION_ERROR_BIRTHDATE_MUST_IN_PAST);
        }

        @Test
        void shouldFailWhenEmailIsNull() {
            assertThatExceptionOfType(NullPointerException.class)
                    .isThrownBy(() -> new Customer(id, FULL_NAME, BIRTH_DATE, null,
                            PHONE, DOCUMENT, true, registeredAt))
                    .withMessage(VALIDATION_ERROR_EMAIL_IS_NULL);
        }

        @ParameterizedTest
        @ValueSource(strings = {"", "  "})
        void shouldFailWhenEmailIsBlank(String email) {
            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy(() -> new Customer(id, FULL_NAME, BIRTH_DATE, email,
                            PHONE, DOCUMENT, true, registeredAt))
                    .withMessage(VALIDATION_ERROR_EMAIL_IS_INVALID);
        }

        @ParameterizedTest
        @ValueSource(strings = {"invalid", "john@", "@gmail.com", "john doe@gmail.com", "john@gmail"})
        void shouldFailWhenEmailIsInvalid(String email) {
            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy(() -> new Customer(id, FULL_NAME, BIRTH_DATE, email,
                            PHONE, DOCUMENT, true, registeredAt))
                    .withMessage(VALIDATION_ERROR_EMAIL_IS_INVALID);
        }

        @Test
        void shouldFailWhenPhoneIsNull() {
            assertThatExceptionOfType(NullPointerException.class)
                    .isThrownBy(() -> new Customer(id, FULL_NAME, BIRTH_DATE, EMAIL,
                            null, DOCUMENT, true, registeredAt))
                    .withMessage(VALIDATION_ERROR_PHONE_IS_NULL);
        }

        @Test
        void shouldFailWhenDocumentIsNull() {
            assertThatExceptionOfType(NullPointerException.class)
                    .isThrownBy(() -> new Customer(id, FULL_NAME, BIRTH_DATE, EMAIL,
                            PHONE, null, true, registeredAt))
                    .withMessage(VALIDATION_ERROR_DOCUMENT_IS_NULL);
        }

        @Test
        void shouldFailWhenRegisteredAtIsNull() {
            assertThatExceptionOfType(NullPointerException.class)
                    .isThrownBy(() -> new Customer(id, FULL_NAME, BIRTH_DATE, EMAIL,
                            PHONE, DOCUMENT, true, null))
                    .withMessage(VALIDATION_ERROR_REGISTERED_AT_IS_NULL);
        }

        @Test
        void shouldFailWhenArchivedIsNull() {
            assertThatExceptionOfType(NullPointerException.class)
                    .isThrownBy(() -> new Customer(id, FULL_NAME, BIRTH_DATE, EMAIL,
                            PHONE, DOCUMENT, true, null, registeredAt, null, 0))
                    .withMessage(VALIDATION_ERROR_ARCHIVED_IS_NULL);
        }
    }

    @Nested
    class PromotionNotifications {

        @Test
        void shouldEnablePromotionNotifications() {
            Customer customer = new Customer(id, FULL_NAME, BIRTH_DATE, EMAIL,
                    PHONE, DOCUMENT, false, registeredAt);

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

            customer.changeName("Jane Doe");

            assertThat(customer.fullName()).isEqualTo("Jane Doe");
        }

        @Test
        void shouldFailWhenNewNameIsNull() {
            Customer customer = newCustomer();

            assertThatExceptionOfType(NullPointerException.class)
                    .isThrownBy(() -> customer.changeName(null))
                    .withMessage(VALIDATION_ERROR_FULLNAME_IS_NULL);
            assertThat(customer.fullName()).isEqualTo(FULL_NAME);
        }

        @Test
        void shouldFailWhenNewNameIsBlank() {
            Customer customer = newCustomer();

            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy(() -> customer.changeName("  "))
                    .withMessage(VALIDATION_ERROR_FULLNAME_IS_BLANK);
            assertThat(customer.fullName()).isEqualTo(FULL_NAME);
        }
    }

    @Nested
    class ChangeEmail {

        @Test
        void shouldChangeEmail() {
            Customer customer = newCustomer();

            customer.changeEmail("jane.doe@gmail.com");

            assertThat(customer.email()).isEqualTo("jane.doe@gmail.com");
        }

        @Test
        void shouldFailWhenNewEmailIsNull() {
            Customer customer = newCustomer();

            assertThatExceptionOfType(NullPointerException.class)
                    .isThrownBy(() -> customer.changeEmail(null))
                    .withMessage(VALIDATION_ERROR_EMAIL_IS_NULL);
            assertThat(customer.email()).isEqualTo(EMAIL);
        }

        @ParameterizedTest
        @ValueSource(strings = {"", "  ", "invalid", "john@", "@gmail.com", "john doe@gmail.com", "john@gmail"})
        void shouldFailWhenNewEmailIsInvalid(String email) {
            Customer customer = newCustomer();

            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy(() -> customer.changeEmail(email))
                    .withMessage(VALIDATION_ERROR_EMAIL_IS_INVALID);
            assertThat(customer.email()).isEqualTo(EMAIL);
        }
    }

    @Nested
    class ChangePhone {

        @Test
        void shouldChangePhone() {
            Customer customer = newCustomer();

            customer.changePhone("123-456-7890");

            assertThat(customer.phone()).isEqualTo("123-456-7890");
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
    class LoyaltyPoints {

        @Test
        void shouldAddLoyaltyPoints() {
            Customer customer = newCustomer();

            customer.addLoyaltyPoints(10);

            assertThat(customer.loyaltyPoints()).isEqualTo(10);
        }

        @Test
        void shouldAccumulateLoyaltyPoints() {
            Customer customer = new Customer(id, FULL_NAME, BIRTH_DATE, EMAIL, PHONE, DOCUMENT,
                    true, false, registeredAt, null, 15);

            customer.addLoyaltyPoints(10);
            customer.addLoyaltyPoints(5);

            assertThat(customer.loyaltyPoints()).isEqualTo(30);
        }

        @Test
        void shouldFailWhenLoyaltyPointsIsNull() {
            Customer customer = newCustomer();

            assertThatExceptionOfType(NullPointerException.class)
                    .isThrownBy(() -> customer.addLoyaltyPoints(null))
                    .withMessage(VALIDATION_ERROR_LOYALTY_POINTS_IS_NULL);
            assertThat(customer.loyaltyPoints()).isZero();
        }

        @ParameterizedTest
        @ValueSource(ints = {0, -1, -100, Integer.MIN_VALUE})
        void shouldFailWhenLoyaltyPointsIsNotPositive(int points) {
            Customer customer = new Customer(id, FULL_NAME, BIRTH_DATE, EMAIL, PHONE, DOCUMENT,
                    true, false, registeredAt, null, 15);

            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy(() -> customer.addLoyaltyPoints(points))
                    .withMessage(VALIDATION_ERROR_LOYALTY_POINTS_MUST_BE_POSITIVE);
            assertThat(customer.loyaltyPoints()).isEqualTo(15);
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

            assertThat(customer.fullName()).isEqualTo("Anonymous");
            assertThat(customer.birthDate()).isNull();
            assertThat(customer.phone()).isEqualTo("000-000-0000");
            assertThat(customer.document()).isEqualTo("000-00-0000");
            assertThat(customer.email())
                    .isNotEqualTo(EMAIL)
                    .endsWith("@anonymous.com");
            assertThat(customer.isPromotionNotificationsAllowed()).isFalse();
        }

        @Test
        void shouldPreserveNonPersonalDataWhenArchived() {
            Customer customer = new Customer(id, FULL_NAME, BIRTH_DATE, EMAIL, PHONE, DOCUMENT,
                    true, false, registeredAt, null, 15);

            customer.archive();

            assertThat(customer.id()).isEqualTo(id);
            assertThat(customer.registeredAt()).isEqualTo(registeredAt);
            assertThat(customer.loyaltyPoints()).isEqualTo(15);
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
            String email = customer.email();

            assertThatExceptionOfType(CustomerArchivedException.class)
                    .isThrownBy(customer::archive)
                    .withMessage(ERROR_CUSTOMER_ARCHIVED);
            assertThat(customer.archivedAt()).isEqualTo(archivedAt);
            assertThat(customer.email()).isEqualTo(email);
        }

        @Test
        void shouldFailWhenChangingNameOfArchivedCustomer() {
            Customer customer = archivedCustomer();

            assertThatExceptionOfType(CustomerArchivedException.class)
                    .isThrownBy(() -> customer.changeName("Jane Doe"))
                    .withMessage(ERROR_CUSTOMER_ARCHIVED);
            assertThat(customer.fullName()).isEqualTo("Anonymous");
        }

        @Test
        void shouldFailWhenChangingEmailOfArchivedCustomer() {
            Customer customer = archivedCustomer();
            String email = customer.email();

            assertThatExceptionOfType(CustomerArchivedException.class)
                    .isThrownBy(() -> customer.changeEmail("jane.doe@gmail.com"))
                    .withMessage(ERROR_CUSTOMER_ARCHIVED);
            assertThat(customer.email()).isEqualTo(email);
        }

        @Test
        void shouldFailWhenChangingPhoneOfArchivedCustomer() {
            Customer customer = archivedCustomer();

            assertThatExceptionOfType(CustomerArchivedException.class)
                    .isThrownBy(() -> customer.changePhone("123-456-7890"))
                    .withMessage(ERROR_CUSTOMER_ARCHIVED);
            assertThat(customer.phone()).isEqualTo("000-000-0000");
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

            assertThatExceptionOfType(CustomerArchivedException.class)
                    .isThrownBy(() -> customer.addLoyaltyPoints(10))
                    .withMessage(ERROR_CUSTOMER_ARCHIVED);
            assertThat(customer.loyaltyPoints()).isZero();
        }

        @Test
        void shouldFailWhenModifyingCustomerLoadedAsArchived() {
            Customer customer = new Customer(id, FULL_NAME, BIRTH_DATE, EMAIL, PHONE, DOCUMENT,
                    false, true, registeredAt, registeredAt.plusDays(1), 0);

            assertThatExceptionOfType(CustomerArchivedException.class)
                    .isThrownBy(() -> customer.changeName("Jane Doe"))
                    .withMessage(ERROR_CUSTOMER_ARCHIVED);
        }
    }

    @Nested
    class Equality {

        @Test
        void shouldBeEqualWhenIdsAreEqual() {
            Customer a = new Customer(id, FULL_NAME, BIRTH_DATE, EMAIL, PHONE, DOCUMENT, true, registeredAt);
            Customer b = new Customer(id, "Other Name", null, "other@gmail.com", "000", "111",
                    false, registeredAt);

            assertThat(a)
                    .isEqualTo(b)
                    .hasSameHashCodeAs(b);
        }

        @Test
        void shouldNotBeEqualWhenIdsAreDifferent() {
            Customer a = newCustomer();
            Customer b = new Customer(IdGenerator.generateTimeBasedUUID(), FULL_NAME, BIRTH_DATE, EMAIL, PHONE,
                    DOCUMENT, true, registeredAt);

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
