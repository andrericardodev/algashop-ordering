package com.algashop.ordering.domain.model.entity;

import com.algashop.ordering.domain.model.exception.CustomerArchivedException;
import com.algashop.ordering.domain.model.valueobject.Address;
import com.algashop.ordering.domain.model.valueobject.BirthDate;
import com.algashop.ordering.domain.model.valueobject.id.CustomerId;
import com.algashop.ordering.domain.model.valueobject.Document;
import com.algashop.ordering.domain.model.valueobject.Email;
import com.algashop.ordering.domain.model.valueobject.FullName;
import com.algashop.ordering.domain.model.valueobject.LoyaltyPoints;
import com.algashop.ordering.domain.model.valueobject.Phone;
import lombok.Builder;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Objects;
import java.util.UUID;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.*;

public class Customer implements AggregateRoot<CustomerId> {
    private CustomerId id;
    /** Version of the stored customer this one was loaded from. Null while it has not been stored. */
    private Long version;
    private FullName fullName;
    private BirthDate birthDate;
    private Email email;
    private Phone phone;
    private Document document;
    private Boolean promotionNotificationsAllowed;
    private Boolean archived;
    private OffsetDateTime registeredAt;
    private OffsetDateTime archivedAt;
    private LoyaltyPoints loyaltyPoints;
    private Address address;

    @Builder(builderClassName = "BrandNewCustomerBuilder", builderMethodName = "brandNew")
    private static Customer createBrandNew(FullName fullName, BirthDate birthDate, Email email, Phone phone,
                                           Document document, Boolean promotionNotificationsAllowed,
                                           Address address) {
        return new Customer(new CustomerId(), null, fullName, birthDate, email, phone, document,
                promotionNotificationsAllowed, false, OffsetDateTime.now(ZoneOffset.UTC), null, LoyaltyPoints.ZERO,
                address);
    }

    @Builder(builderClassName = "ExistingCustomerBuilder", builderMethodName = "existing")
    private Customer(CustomerId id, Long version, FullName fullName, BirthDate birthDate, Email email,
                     Phone phone, Document document, Boolean promotionNotificationsAllowed, Boolean archived,
                     OffsetDateTime registeredAt, OffsetDateTime archivedAt, LoyaltyPoints loyaltyPoints,
                     Address address) {
        this.setId(id);
        this.setVersion(version);
        this.setFullName(fullName);
        this.setBirthDate(birthDate);
        this.setEmail(email);
        this.setPhone(phone);
        this.setDocument(document);
        this.setPromotionNotificationsAllowed(promotionNotificationsAllowed);
        this.setArchived(archived);
        this.setRegisteredAt(registeredAt);
        this.setArchivedAt(archivedAt);
        this.setLoyaltyPoints(loyaltyPoints);
        this.setAddress(address);
    }

    public void addLoyaltyPoints(LoyaltyPoints loyaltyPoints) {
        this.verifyIfChangeable();
        this.setLoyaltyPoints(this.loyaltyPoints().add(loyaltyPoints));
    }

    public void archive() {
        this.verifyIfChangeable();
        this.setArchived(true);
        this.setArchivedAt(OffsetDateTime.now(ZoneOffset.UTC));
        this.setFullName(new FullName("Anonymous", "Anonymous"));
        this.setBirthDate(null);
        this.setEmail(new Email(UUID.randomUUID() + "@anonymous.com"));
        this.setPhone(new Phone("000-000-0000"));
        this.setDocument(new Document("000-00-0000"));
        this.setPromotionNotificationsAllowed(false);
        this.setAddress(this.address().toBuilder()
                .number("Anonymized")
                .complement(null)
                .build());
    }

    public void enablePromotionNotifications() {
        this.verifyIfChangeable();
        this.setPromotionNotificationsAllowed(true);
    }

    public void disablePromotionNotifications() {
        this.verifyIfChangeable();
        this.setPromotionNotificationsAllowed(false);
    }

    public void changeName(FullName fullName) {
        this.verifyIfChangeable();
        this.setFullName(fullName);
    }

    public void changeEmail(Email email) {
        this.verifyIfChangeable();
        this.setEmail(email);
    }

    public void changePhone(Phone phone) {
        this.verifyIfChangeable();
        this.setPhone(phone);
    }

    public void changeAddress(Address address) {
        this.verifyIfChangeable();
        this.setAddress(address);
    }

    private void verifyIfChangeable() {
        if (Boolean.TRUE.equals(this.isArchived())) {
            throw new CustomerArchivedException();
        }
    }

    @Override
    public CustomerId id() {
        return id;
    }

    public Long version() {
        return version;
    }

    public FullName fullName() {
        return fullName;
    }

    public BirthDate birthDate() {
        return birthDate;
    }

    public Email email() {
        return email;
    }

    public Phone phone() {
        return phone;
    }

    public Document document() {
        return document;
    }

    public Boolean isPromotionNotificationsAllowed() {
        return promotionNotificationsAllowed;
    }

    public Boolean isArchived() {
        return archived;
    }

    public OffsetDateTime registeredAt() {
        return registeredAt;
    }

    public OffsetDateTime archivedAt() {
        return archivedAt;
    }

    public LoyaltyPoints loyaltyPoints() {
        return loyaltyPoints;
    }

    public Address address() {
        return address;
    }

    private void setId(CustomerId id) {
        Objects.requireNonNull(id, VALIDATION_ERROR_ID_IS_NULL);
        this.id = id;
    }

    private void setVersion(Long version) {
        this.version = version;
    }

    private void setFullName(FullName fullName) {
        Objects.requireNonNull(fullName, VALIDATION_ERROR_FULLNAME_IS_NULL);
        this.fullName = fullName;
    }

    private void setBirthDate(BirthDate birthDate) {
        this.birthDate = birthDate;
    }

    private void setEmail(Email email) {
        Objects.requireNonNull(email, VALIDATION_ERROR_EMAIL_IS_NULL);
        this.email = email;
    }

    private void setPhone(Phone phone) {
        Objects.requireNonNull(phone, VALIDATION_ERROR_PHONE_IS_NULL);
        this.phone = phone;
    }

    private void setDocument(Document document) {
        Objects.requireNonNull(document, VALIDATION_ERROR_DOCUMENT_IS_NULL);
        this.document = document;
    }

    private void setPromotionNotificationsAllowed(Boolean promotionNotificationsAllowed) {
        this.promotionNotificationsAllowed = promotionNotificationsAllowed;
    }

    private void setArchived(Boolean archived) {
        Objects.requireNonNull(archived, VALIDATION_ERROR_ARCHIVED_IS_NULL);
        this.archived = archived;
    }

    private void setRegisteredAt(OffsetDateTime registeredAt) {
        Objects.requireNonNull(registeredAt, VALIDATION_ERROR_REGISTERED_AT_IS_NULL);
        this.registeredAt = registeredAt;
    }

    private void setArchivedAt(OffsetDateTime archivedAt) {
        this.archivedAt = archivedAt;
    }

    private void setLoyaltyPoints(LoyaltyPoints loyaltyPoints) {
        Objects.requireNonNull(loyaltyPoints, VALIDATION_ERROR_LOYALTY_POINTS_IS_NULL);
        this.loyaltyPoints = loyaltyPoints;
    }

    private void setAddress(Address address) {
        Objects.requireNonNull(address, VALIDATION_ERROR_ADDRESS_IS_NULL);
        this.address = address;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Customer customer = (Customer) o;
        return Objects.equals(id, customer.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
