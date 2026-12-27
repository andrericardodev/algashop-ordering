package com.algashop.ordering.domain.model.entity;

import com.algashop.ordering.domain.model.exception.ShoppingCartDoesNotContainItemException;
import com.algashop.ordering.domain.model.exception.ShoppingCartDoesNotContainProductException;
import com.algashop.ordering.domain.model.valueobject.Money;
import com.algashop.ordering.domain.model.valueobject.Product;
import com.algashop.ordering.domain.model.valueobject.Quantity;
import com.algashop.ordering.domain.model.valueobject.id.CustomerId;
import com.algashop.ordering.domain.model.valueobject.id.ProductId;
import com.algashop.ordering.domain.model.valueobject.id.ShoppingCartId;
import com.algashop.ordering.domain.model.valueobject.id.ShoppingCartItemId;
import lombok.Builder;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.*;

public class ShoppingCart implements AggregateRoot<ShoppingCartId> {
    private ShoppingCartId id;
    private CustomerId customerId;
    private Money totalAmount;
    private Quantity totalItems;
    private OffsetDateTime createdAt;
    private Set<ShoppingCartItem> items;

    public static ShoppingCart startShopping(CustomerId customerId) {
        return new ShoppingCart(new ShoppingCartId(), customerId, Money.ZERO, Quantity.ZERO,
                OffsetDateTime.now(ZoneOffset.UTC), Set.of());
    }

    @Builder(builderClassName = "ExistingShoppingCartBuilder", builderMethodName = "existing")
    private ShoppingCart(ShoppingCartId id, CustomerId customerId, Money totalAmount, Quantity totalItems,
                         OffsetDateTime createdAt, Set<ShoppingCartItem> items) {
        this.setId(id);
        this.setCustomerId(customerId);
        this.setTotalAmount(totalAmount);
        this.setTotalItems(totalItems);
        this.setCreatedAt(createdAt);
        this.setItems(items);
    }

    public void empty() {
        this.items.clear();
        this.recalculateTotals();
    }

    /** Adding a product already in the cart increases its item quantity and refreshes it with the product data. */
    public void addItem(Product product, Quantity quantity) {
        Objects.requireNonNull(product, VALIDATION_ERROR_PRODUCT_IS_NULL);
        Objects.requireNonNull(quantity, VALIDATION_ERROR_QUANTITY_IS_NULL);
        if (quantity.compareTo(Quantity.ZERO) <= 0) {
            throw new IllegalArgumentException(VALIDATION_ERROR_QUANTITY_MUST_BE_POSITIVE);
        }
        product.checkOutOfStock();
        this.items.stream()
                .filter(item -> item.productId().equals(product.id()))
                .findFirst()
                .ifPresentOrElse(item -> {
                    item.changeQuantity(item.quantity().add(quantity));
                    item.refresh(product);
                }, () -> this.items.add(ShoppingCartItem.brandNew()
                        .shoppingCartId(this.id())
                        .productId(product.id())
                        .productName(product.name())
                        .price(product.price())
                        .quantity(quantity)
                        .available(product.inStock())
                        .build()));
        this.recalculateTotals();
    }

    public void removeItem(ShoppingCartItemId shoppingCartItemId) {
        this.items.remove(this.findItem(shoppingCartItemId));
        this.recalculateTotals();
    }

    public void refreshItem(Product product) {
        Objects.requireNonNull(product, VALIDATION_ERROR_PRODUCT_IS_NULL);
        this.findItem(product.id()).refresh(product);
        this.recalculateTotals();
    }

    public void changeItemQuantity(ShoppingCartItemId shoppingCartItemId, Quantity quantity) {
        this.findItem(shoppingCartItemId).changeQuantity(quantity);
        this.recalculateTotals();
    }

    public ShoppingCartItem findItem(ShoppingCartItemId shoppingCartItemId) {
        Objects.requireNonNull(shoppingCartItemId, VALIDATION_ERROR_SHOPPING_CART_ITEM_ID_IS_NULL);
        return this.items.stream()
                .filter(item -> item.id().equals(shoppingCartItemId))
                .findFirst()
                .orElseThrow(() -> new ShoppingCartDoesNotContainItemException(this.id(), shoppingCartItemId));
    }

    public ShoppingCartItem findItem(ProductId productId) {
        Objects.requireNonNull(productId, VALIDATION_ERROR_PRODUCT_ID_IS_NULL);
        return this.items.stream()
                .filter(item -> item.productId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new ShoppingCartDoesNotContainProductException(this.id(), productId));
    }

    public boolean containsUnavailableItems() {
        return this.items.stream().anyMatch(item -> !item.isAvailable());
    }

    public boolean isEmpty() {
        return this.items.isEmpty();
    }

    private void recalculateTotals() {
        this.setTotalAmount(this.items.stream().map(ShoppingCartItem::totalAmount).reduce(Money.ZERO, Money::add));
        this.setTotalItems(this.items.stream().map(ShoppingCartItem::quantity).reduce(Quantity.ZERO, Quantity::add));
    }

    @Override
    public ShoppingCartId id() {
        return id;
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

    public OffsetDateTime createdAt() {
        return createdAt;
    }

    public Set<ShoppingCartItem> items() {
        return Collections.unmodifiableSet(items);
    }

    private void setId(ShoppingCartId id) {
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

    private void setTotalItems(Quantity totalItems) {
        Objects.requireNonNull(totalItems, VALIDATION_ERROR_TOTAL_ITEMS_IS_NULL);
        this.totalItems = totalItems;
    }

    private void setCreatedAt(OffsetDateTime createdAt) {
        Objects.requireNonNull(createdAt, VALIDATION_ERROR_CREATED_AT_IS_NULL);
        this.createdAt = createdAt;
    }

    private void setItems(Set<ShoppingCartItem> items) {
        Objects.requireNonNull(items, VALIDATION_ERROR_SHOPPING_CART_ITEMS_IS_NULL);
        this.items = new HashSet<>(items);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ShoppingCart that = (ShoppingCart) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
