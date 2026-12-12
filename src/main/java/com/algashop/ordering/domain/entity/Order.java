package com.algashop.ordering.domain.entity;

import com.algashop.ordering.domain.exception.OrderCannotBePlacedException;
import com.algashop.ordering.domain.exception.OrderItemNotFoundException;
import com.algashop.ordering.domain.exception.OrderNotEditableException;
import com.algashop.ordering.domain.exception.OrderStatusCannotBeChangedException;
import com.algashop.ordering.domain.valueobject.BillingInfo;
import com.algashop.ordering.domain.valueobject.id.CustomerId;
import com.algashop.ordering.domain.valueobject.Money;
import com.algashop.ordering.domain.valueobject.id.OrderId;
import com.algashop.ordering.domain.valueobject.id.OrderItemId;
import com.algashop.ordering.domain.valueobject.id.ProductId;
import com.algashop.ordering.domain.valueobject.Product;
import com.algashop.ordering.domain.valueobject.Quantity;
import com.algashop.ordering.domain.valueobject.ShippingInfo;
import lombok.Builder;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static com.algashop.ordering.domain.exception.ErrorMessages.*;

public class Order {
    private OrderId id;
    private CustomerId customerId;
    private Money totalAmount;
    private Money shippingCost;
    private Quantity totalItems;
    private OffsetDateTime placedAt;
    private OffsetDateTime paidAt;
    private OffsetDateTime readyAt;
    private OffsetDateTime canceledAt;
    private LocalDate expectedDeliveryDate;
    private ShippingInfo shipping;
    private BillingInfo billing;
    private PaymentMethod paymentMethod;
    private OrderStatus status;
    private List<OrderItem> items;

    public static Order draft(CustomerId customerId) {
        return new Order(new OrderId(), customerId, Money.ZERO, Money.ZERO, Quantity.ZERO, null, null, null, null,
                null, null, null, null, OrderStatus.DRAFT, List.of());
    }

    @Builder(builderClassName = "ExistingOrderBuilder", builderMethodName = "existing")
    private Order(OrderId id, CustomerId customerId, Money totalAmount, Money shippingCost, Quantity totalItems,
                  OffsetDateTime placedAt, OffsetDateTime paidAt, OffsetDateTime readyAt, OffsetDateTime canceledAt,
                  LocalDate expectedDeliveryDate, ShippingInfo shipping, BillingInfo billing,
                  PaymentMethod paymentMethod, OrderStatus status, List<OrderItem> items) {
        this.setId(id);
        this.setCustomerId(customerId);
        this.setTotalAmount(totalAmount);
        this.setShippingCost(shippingCost);
        this.setTotalItems(totalItems);
        this.setPlacedAt(placedAt);
        this.setPaidAt(paidAt);
        this.setReadyAt(readyAt);
        this.setCanceledAt(canceledAt);
        this.setExpectedDeliveryDate(expectedDeliveryDate);
        this.setShipping(shipping);
        this.setBilling(billing);
        this.setPaymentMethod(paymentMethod);
        this.setStatus(status);
        this.setItems(items);
    }

    /** Adding a product already in the order increases its item quantity and updates it to the given name and price. */
    public void addItem(Product product, Quantity quantity) {
        this.verifyIfEditable();
        Objects.requireNonNull(product, VALIDATION_ERROR_PRODUCT_IS_NULL);
        product.checkOutOfStock();
        this.findItemByProduct(product.id()).ifPresentOrElse(
                item -> item.increase(product, quantity),
                () -> this.items.add(this.createItem(product, quantity)));
        this.recalculateTotals();
    }

    public void removeItem(OrderItemId orderItemId) {
        this.verifyIfEditable();
        this.items.remove(this.findItem(orderItemId));
        this.recalculateTotals();
    }

    public void changeItemQuantity(OrderItemId orderItemId, Quantity quantity) {
        this.verifyIfEditable();
        this.findItem(orderItemId).changeQuantity(quantity);
        this.recalculateTotals();
    }

    public void changeBilling(BillingInfo billing) {
        this.verifyIfEditable();
        Objects.requireNonNull(billing, VALIDATION_ERROR_BILLING_INFO_IS_NULL);
        this.setBilling(billing);
    }

    public void changePaymentMethod(PaymentMethod paymentMethod) {
        this.verifyIfEditable();
        Objects.requireNonNull(paymentMethod, VALIDATION_ERROR_PAYMENT_METHOD_IS_NULL);
        this.setPaymentMethod(paymentMethod);
    }

    public void changeShipping(ShippingInfo shipping, Money shippingCost, LocalDate expectedDeliveryDate) {
        this.verifyIfEditable();
        Objects.requireNonNull(shipping, VALIDATION_ERROR_SHIPPING_INFO_IS_NULL);
        Objects.requireNonNull(shippingCost, VALIDATION_ERROR_SHIPPING_COST_IS_NULL);
        Objects.requireNonNull(expectedDeliveryDate, VALIDATION_ERROR_EXPECTED_DELIVERY_DATE_IS_NULL);
        if (expectedDeliveryDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(VALIDATION_ERROR_EXPECTED_DELIVERY_DATE_IN_PAST);
        }
        this.setShipping(shipping);
        this.setShippingCost(shippingCost);
        this.setExpectedDeliveryDate(expectedDeliveryDate);
        this.recalculateTotals();
    }

    public void place() {
        this.verifyIfStatusCanChangeTo(OrderStatus.PLACED);
        this.verifyIfReadyToBePlaced();
        this.setStatus(OrderStatus.PLACED);
        this.setPlacedAt(OffsetDateTime.now(ZoneOffset.UTC));
    }

    public void markAsPaid() {
        this.verifyIfStatusCanChangeTo(OrderStatus.PAID);
        this.setStatus(OrderStatus.PAID);
        this.setPaidAt(OffsetDateTime.now(ZoneOffset.UTC));
    }

    public void markAsReady() {
        this.verifyIfStatusCanChangeTo(OrderStatus.READY);
        this.setStatus(OrderStatus.READY);
        this.setReadyAt(OffsetDateTime.now(ZoneOffset.UTC));
    }

    public void cancel() {
        this.verifyIfStatusCanChangeTo(OrderStatus.CANCELED);
        this.setStatus(OrderStatus.CANCELED);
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

    private OrderItem findItem(OrderItemId orderItemId) {
        Objects.requireNonNull(orderItemId, VALIDATION_ERROR_ID_IS_NULL);
        return this.items.stream()
                .filter(item -> item.id().equals(orderItemId))
                .findFirst()
                .orElseThrow(() -> new OrderItemNotFoundException(this.id(), orderItemId));
    }

    private void verifyIfEditable() {
        if (!this.isDraft()) {
            throw new OrderNotEditableException(this.id(), this.status());
        }
    }

    private void verifyIfStatusCanChangeTo(OrderStatus newStatus) {
        if (!this.status().canChangeTo(newStatus)) {
            throw new OrderStatusCannotBeChangedException(this.id(), this.status(), newStatus);
        }
    }

    private void verifyIfReadyToBePlaced() {
        if (this.items.isEmpty()) {
            throw new OrderCannotBePlacedException(ERROR_ORDER_WITHOUT_ITEMS, this.id());
        }
        if (this.shipping() == null) {
            throw new OrderCannotBePlacedException(ERROR_ORDER_WITHOUT_SHIPPING, this.id());
        }
        if (this.billing() == null) {
            throw new OrderCannotBePlacedException(ERROR_ORDER_WITHOUT_BILLING, this.id());
        }
        if (this.paymentMethod() == null) {
            throw new OrderCannotBePlacedException(ERROR_ORDER_WITHOUT_PAYMENT_METHOD, this.id());
        }
    }

    private void recalculateTotals() {
        this.setTotalItems(this.items.stream().map(OrderItem::quantity).reduce(Quantity.ZERO, Quantity::add));
        this.setTotalAmount(this.items.stream().map(OrderItem::totalAmount).reduce(this.shippingCost(), Money::add));
    }

    public OrderId id() {
        return id;
    }

    public CustomerId customerId() {
        return customerId;
    }

    public Money totalAmount() {
        return totalAmount;
    }

    public Money shippingCost() {
        return shippingCost;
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

    public LocalDate expectedDeliveryDate() {
        return expectedDeliveryDate;
    }

    public ShippingInfo shipping() {
        return shipping;
    }

    public BillingInfo billing() {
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

    private void setCustomerId(CustomerId customerId) {
        Objects.requireNonNull(customerId, VALIDATION_ERROR_CUSTOMER_ID_IS_NULL);
        this.customerId = customerId;
    }

    private void setTotalAmount(Money totalAmount) {
        Objects.requireNonNull(totalAmount, VALIDATION_ERROR_TOTAL_AMOUNT_IS_NULL);
        this.totalAmount = totalAmount;
    }

    private void setShippingCost(Money shippingCost) {
        Objects.requireNonNull(shippingCost, VALIDATION_ERROR_SHIPPING_COST_IS_NULL);
        this.shippingCost = shippingCost;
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

    private void setExpectedDeliveryDate(LocalDate expectedDeliveryDate) {
        this.expectedDeliveryDate = expectedDeliveryDate;
    }

    private void setShipping(ShippingInfo shipping) {
        this.shipping = shipping;
    }

    private void setBilling(BillingInfo billing) {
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
