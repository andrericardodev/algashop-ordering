package com.algashop.ordering.infrastructure.persistence.entity;

import com.algashop.ordering.infrastructure.persistence.embeddable.BillingEmbeddable;
import com.algashop.ordering.infrastructure.persistence.embeddable.ShippingEmbeddable;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "\"order\"")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString(of = "id")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class OrderPersistenceEntity {

    @Id
    @EqualsAndHashCode.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private CustomerPersistenceEntity customer;

    private BigDecimal totalAmount;
    private Integer totalItems;
    private String status;
    private String paymentMethod;
    private OffsetDateTime placedAt;
    private OffsetDateTime paidAt;
    private OffsetDateTime canceledAt;
    private OffsetDateTime readyAt;

    @Embedded
    @AttributeOverride(name = "recipient.firstName", column = @Column(name = "billing_recipient_first_name"))
    @AttributeOverride(name = "recipient.lastName", column = @Column(name = "billing_recipient_last_name"))
    @AttributeOverride(name = "recipient.document", column = @Column(name = "billing_recipient_document"))
    @AttributeOverride(name = "recipient.phone", column = @Column(name = "billing_recipient_phone"))
    @AttributeOverride(name = "email", column = @Column(name = "billing_email"))
    @AttributeOverride(name = "address.street", column = @Column(name = "billing_address_street"))
    @AttributeOverride(name = "address.number", column = @Column(name = "billing_address_number"))
    @AttributeOverride(name = "address.complement", column = @Column(name = "billing_address_complement"))
    @AttributeOverride(name = "address.neighborhood", column = @Column(name = "billing_address_neighborhood"))
    @AttributeOverride(name = "address.city", column = @Column(name = "billing_address_city"))
    @AttributeOverride(name = "address.state", column = @Column(name = "billing_address_state"))
    @AttributeOverride(name = "address.zipCode", column = @Column(name = "billing_address_zip_code"))
    private BillingEmbeddable billing;

    @Embedded
    @AttributeOverride(name = "recipient.firstName", column = @Column(name = "shipping_recipient_first_name"))
    @AttributeOverride(name = "recipient.lastName", column = @Column(name = "shipping_recipient_last_name"))
    @AttributeOverride(name = "recipient.document", column = @Column(name = "shipping_recipient_document"))
    @AttributeOverride(name = "recipient.phone", column = @Column(name = "shipping_recipient_phone"))
    @AttributeOverride(name = "address.street", column = @Column(name = "shipping_address_street"))
    @AttributeOverride(name = "address.number", column = @Column(name = "shipping_address_number"))
    @AttributeOverride(name = "address.complement", column = @Column(name = "shipping_address_complement"))
    @AttributeOverride(name = "address.neighborhood", column = @Column(name = "shipping_address_neighborhood"))
    @AttributeOverride(name = "address.city", column = @Column(name = "shipping_address_city"))
    @AttributeOverride(name = "address.state", column = @Column(name = "shipping_address_state"))
    @AttributeOverride(name = "address.zipCode", column = @Column(name = "shipping_address_zip_code"))
    @AttributeOverride(name = "cost", column = @Column(name = "shipping_cost"))
    @AttributeOverride(name = "expectedDeliveryDate", column = @Column(name = "shipping_expected_delivery_date"))
    private ShippingEmbeddable shipping;

    /** Changed only through {@link #replaceItems}. Ids are time-sorted, so ordering by them keeps the insertion order. */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    @Setter(AccessLevel.NONE)
    @Builder.Default
    private List<OrderItemPersistenceEntity> items = new ArrayList<>();

    @CreatedBy
    @Column(updatable = false)
    private UUID createdByUserId;

    @LastModifiedDate
    private OffsetDateTime lastModifiedAt;

    @LastModifiedBy
    private UUID lastModifiedByUserId;

    @Version
    private Long version;

    /** Does not load the customer, since its reference already holds the id. */
    public UUID getCustomerId() {
        return customer == null ? null : customer.getId();
    }

    /** Keeps the same collection instance, which Hibernate requires to delete the removed items. */
    public void replaceItems(List<OrderItemPersistenceEntity> newItems) {
        List<OrderItemPersistenceEntity> replacement = List.copyOf(newItems);
        replacement.forEach(item -> item.setOrder(this));
        this.items.clear();
        this.items.addAll(replacement);
    }
}
