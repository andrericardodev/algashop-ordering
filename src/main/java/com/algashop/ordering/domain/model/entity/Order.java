package com.algashop.ordering.domain.model.entity;

import com.algashop.ordering.domain.model.exception.OrderCannotBePlacedException;
import com.algashop.ordering.domain.model.exception.OrderDoesNotContainOrderItemException;
import com.algashop.ordering.domain.model.exception.OrderCannotBeEditedException;
import com.algashop.ordering.domain.model.exception.OrderStatusCannotBeChangedException;
import com.algashop.ordering.domain.model.valueobject.Billing;
import com.algashop.ordering.domain.model.valueobject.id.CustomerId;
import com.algashop.ordering.domain.model.valueobject.Money;
import com.algashop.ordering.domain.model.valueobject.id.OrderId;
import com.algashop.ordering.domain.model.valueobject.id.OrderItemId;
import com.algashop.ordering.domain.model.valueobject.id.ProductId;
import com.algashop.ordering.domain.model.valueobject.Product;
import com.algashop.ordering.domain.model.valueobject.Quantity;
import com.algashop.ordering.domain.model.valueobject.Shipping;
import lombok.Builder;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.*;

public class Order implements AggregateRoot<OrderId> {
    private OrderId id;
    /** Version of the stored order this one was loaded from. Null while it has not been stored. */
    private Long version;
    private CustomerId customerId;
    private Money totalAmount;
    private Quantity totalItems;
    private OffsetDateTime placedAt;
    private OffsetDateTime paidAt;
    private OffsetDateTime readyAt;
    private OffsetDateTime canceledAt;
    private Shipping shipping;
    private Billing billing;
    private PaymentMethod paymentMethod;
    private OrderStatus status;
    private List<OrderItem> items;

    public static Order draft(CustomerId customerId) {
        return new Order(new OrderId(), null, customerId, Money.ZERO, Quantity.ZERO, null, null, null, null,
                null, null, null, OrderStatus.DRAFT, List.of());
    }

    @Builder(builderClassName = "ExistingOrderBuilder", builderMethodName = "existing")
    private Order(OrderId id, Long version, CustomerId customerId, Money totalAmount, Quantity totalItems,
                  OffsetDateTime placedAt, OffsetDateTime paidAt, OffsetDateTime readyAt, OffsetDateTime canceledAt,
                  Shipping shipping, Billing billing, PaymentMethod paymentMethod, OrderStatus status,
                  List<OrderItem> items) {
        this.setId(id);
        this.setVersion(version);
        this.setCustomerId(customerId);
        this.setTotalAmount(totalAmount);
        this.setTotalItems(totalItems);
        this.setPlacedAt(placedAt);
        this.setPaidAt(paidAt);
        this.setReadyAt(readyAt);
        this.setCanceledAt(canceledAt);
        this.setShipping(shipping);
        this.setBilling(billing);
        this.setPaymentMethod(paymentMethod);
        this.setStatus(status);
        this.setItems(items);
    }

    /** Adding a product already in the order increases its item quantity and updates it to the given name and price. */
    public void addItem(Product product, Quantity quantity) {
        this.verifyIfChangeable();
        Objects.requireNonNull(product, VALIDATION_ERROR_PRODUCT_IS_NULL);
        product.checkOutOfStock();
        this.findItemByProduct(product.id()).ifPresentOrElse(
                item -> item.increase(product, quantity),
                () -> this.items.add(this.createItem(product, quantity)));
        this.recalculateTotals();
    }

    public void removeItem(OrderItemId orderItemId) {
        Objects.requireNonNull(orderItemId, VALIDATION_ERROR_ID_IS_NULL);
        this.verifyIfChangeable();
        this.items.remove(this.findOrderItem(orderItemId));
        this.recalculateTotals();
    }

    public void changeItemQuantity(OrderItemId orderItemId, Quantity quantity) {
        this.verifyIfChangeable();
        Objects.requireNonNull(orderItemId, VALIDATION_ERROR_ID_IS_NULL);
        this.findOrderItem(orderItemId).changeQuantity(quantity);
        this.recalculateTotals();
    }

    public void changeBilling(Billing billing) {
        this.verifyIfChangeable();
        Objects.requireNonNull(billing, VALIDATION_ERROR_BILLING_IS_NULL);
        this.setBilling(billing);
    }

    public void changePaymentMethod(PaymentMethod paymentMethod) {
        this.verifyIfChangeable();
        Objects.requireNonNull(paymentMethod, VALIDATION_ERROR_PAYMENT_METHOD_IS_NULL);
        this.setPaymentMethod(paymentMethod);
    }

    public void changeShipping(Shipping shipping) {
        this.verifyIfChangeable();
        Objects.requireNonNull(shipping, VALIDATION_ERROR_SHIPPING_IS_NULL);
        if (isDeliveryDateInPast(shipping)) {
            throw new IllegalArgumentException(VALIDATION_ERROR_EXPECTED_DELIVERY_DATE_IN_PAST);
        }
        this.setShipping(shipping);
        this.recalculateTotals();
    }

    public void place() {
        this.verifyIfReadyToBePlaced();
        this.verifyIfStatusCanChangeTo(OrderStatus.PLACED);
        this.verifyIfDeliveryDateIsStillValid();
        this.changeStatus(OrderStatus.PLACED);
        this.setPlacedAt(OffsetDateTime.now(ZoneOffset.UTC));
    }

    public void markAsPaid() {
        this.changeStatus(OrderStatus.PAID);
        this.setPaidAt(OffsetDateTime.now(ZoneOffset.UTC));
    }

    public void markAsReady() {
        this.changeStatus(OrderStatus.READY);
        this.setReadyAt(OffsetDateTime.now(ZoneOffset.UTC));
    }

    public void cancel() {
        this.changeStatus(OrderStatus.CANCELED);
        this.setCanceledAt(OffsetDateTime.now(ZoneOffset.UTC));
    }

    public boolean isDraft() {
        return this.status == OrderStatus.DRAFT;
    }

    public boolean isPlaced() {
        return this.status == OrderStatus.PLACED;
    }

    public boolean isPaid() {
        return this.status == OrderStatus.PAID;
    }

    public boolean isReady() {
        return this.status == OrderStatus.READY;
    }

    public boolean isCanceled() {
        return this.status == OrderStatus.CANCELED;
    }

    private OrderItem createItem(Product product, Quantity quantity) {
        return OrderItem.brandNew()
                .orderId(this.id())
                .productId(product.id())
                .productName(product.name())
                .price(product.price())
                .quantity(quantity)
                .build();
    }

    private Optional<OrderItem> findItemByProduct(ProductId productId) {
        return this.items.stream()
                .filter(item -> item.productId().equals(productId))
                .findFirst();
    }

    private OrderItem findOrderItem(OrderItemId orderItemId) {
        return this.items.stream()
                .filter(item -> item.id().equals(orderItemId))
                .findFirst()
                .orElseThrow(() -> new OrderDoesNotContainOrderItemException(this.id(), orderItemId));
    }

    private void verifyIfChangeable() {
        if (!this.isDraft()) {
            throw new OrderCannotBeEditedException(this.id(), this.status());
        }
    }

    private void changeStatus(OrderStatus newStatus) {
        this.verifyIfStatusCanChangeTo(newStatus);
        this.setStatus(newStatus);
    }

    private void verifyIfStatusCanChangeTo(OrderStatus newStatus) {
        if (!this.status().canChangeTo(newStatus)) {
            throw new OrderStatusCannotBeChangedException(this.id(), this.status(), newStatus);
        }
    }

    private void verifyIfReadyToBePlaced() {
        if (this.items.isEmpty()) {
            throw OrderCannotBePlacedException.withoutItems(this.id());
        }
        if (this.shipping() == null) {
            throw OrderCannotBePlacedException.withoutShipping(this.id());
        }
        if (this.billing() == null) {
            throw OrderCannotBePlacedException.withoutBilling(this.id());
        }
        if (this.paymentMethod() == null) {
            throw OrderCannotBePlacedException.withoutPaymentMethod(this.id());
        }
    }

    /** A draft may be placed long after its shipping was chosen. */
    private void verifyIfDeliveryDateIsStillValid() {
        if (isDeliveryDateInPast(this.shipping())) {
            throw OrderCannotBePlacedException.withExpectedDeliveryDateInPast(this.id());
        }
    }

    private static boolean isDeliveryDateInPast(Shipping shipping) {
        return shipping.isExpectedBefore(LocalDate.now(ZoneOffset.UTC));
    }

    private Money shippingCost() {
        return this.shipping() == null ? Money.ZERO : this.shipping().cost();
    }

    private void recalculateTotals() {
        this.setTotalItems(this.items.stream().map(OrderItem::quantity).reduce(Quantity.ZERO, Quantity::add));
        this.setTotalAmount(this.items.stream().map(OrderItem::totalAmount).reduce(this.shippingCost(), Money::add));
    }

    @Override
    public OrderId id() {
        return id;
    }

    public Long version() {
        return version;
    }

    public CustomerId customerId() {
        return customerId;
    }

    public Money totalAmount() {
        return totalAmount;
    }

    public Quantity totalItems() {
        return totalItems;
    }

    public OffsetDateTime placedAt() {
        return placedAt;
    }

    public OffsetDateTime paidAt() {
        return paidAt;
    }

    public OffsetDateTime readyAt() {
        return readyAt;
    }

    public OffsetDateTime canceledAt() {
        return canceledAt;
    }

    public Shipping shipping() {
        return shipping;
    }

    public Billing billing() {
        return billing;
    }

    public PaymentMethod paymentMethod() {
        return paymentMethod;
    }

    public OrderStatus status() {
        return status;
    }

    public List<OrderItem> items() {
        return Collections.unmodifiableList(items);
    }

    private void setId(OrderId id) {
        Objects.requireNonNull(id, VALIDATION_ERROR_ID_IS_NULL);
        this.id = id;
    }

    private void setVersion(Long version) {
        this.version = version;
    }

    private void setCustomerId(CustomerId customerId) {
        Objects.requireNonNull(customerId, VALIDATION_ERROR_CUSTOMER_ID_IS_NULL);
        this.customerId = customerId;
    }

    private void setTotalAmount(Money totalAmount) {
        Objects.requireNonNull(totalAmount, VALIDATION_ERROR_TOTAL_AMOUNT_IS_NULL);
        this.totalAmount = totalAmount;
    }

    private void setTotalItems(Quantity totalItems) {
        Objects.requireNonNull(totalItems, VALIDATION_ERROR_TOTAL_ITEMS_IS_NULL);
        this.totalItems = totalItems;
    }

    private void setPlacedAt(OffsetDateTime placedAt) {
        this.placedAt = placedAt;
    }

    private void setPaidAt(OffsetDateTime paidAt) {
        this.paidAt = paidAt;
    }

    private void setReadyAt(OffsetDateTime readyAt) {
        this.readyAt = readyAt;
    }

    private void setCanceledAt(OffsetDateTime canceledAt) {
        this.canceledAt = canceledAt;
    }

    private void setShipping(Shipping shipping) {
        this.shipping = shipping;
    }

    private void setBilling(Billing billing) {
        this.billing = billing;
    }

    private void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    private void setStatus(OrderStatus status) {
        Objects.requireNonNull(status, VALIDATION_ERROR_ORDER_STATUS_IS_NULL);
        this.status = status;
    }

    private void setItems(List<OrderItem> items) {
        Objects.requireNonNull(items, VALIDATION_ERROR_ORDER_ITEMS_IS_NULL);
        this.items = new ArrayList<>(items);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Order order = (Order) o;
        return Objects.equals(id, order.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
