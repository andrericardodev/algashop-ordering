package com.algashop.ordering.domain.model.entity;

import com.algashop.ordering.domain.model.exception.ShoppingCartItemIncompatibleProductException;
import com.algashop.ordering.domain.model.valueobject.Money;
import com.algashop.ordering.domain.model.valueobject.Product;
import com.algashop.ordering.domain.model.valueobject.ProductName;
import com.algashop.ordering.domain.model.valueobject.Quantity;
import com.algashop.ordering.domain.model.valueobject.id.ProductId;
import com.algashop.ordering.domain.model.valueobject.id.ShoppingCartId;
import com.algashop.ordering.domain.model.valueobject.id.ShoppingCartItemId;
import lombok.Builder;

import java.util.Objects;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.*;

public class ShoppingCartItem {
    private ShoppingCartItemId id;
    private ShoppingCartId shoppingCartId;
    private ProductId productId;
    private ProductName productName;
    private Money price;
    private Quantity quantity;
    private Boolean available;
    private Money totalAmount;

    @Builder(builderClassName = "BrandNewShoppingCartItemBuilder", builderMethodName = "brandNew")
    private static ShoppingCartItem createBrandNew(ShoppingCartId shoppingCartId, ProductId productId,
                                                   ProductName productName, Money price, Quantity quantity,
                                                   Boolean available) {
        ShoppingCartItem item = new ShoppingCartItem(new ShoppingCartItemId(), shoppingCartId, productId, productName,
                price, quantity, available, Money.ZERO);
        item.recalculateTotals();
        return item;
    }

    @Builder(builderClassName = "ExistingShoppingCartItemBuilder", builderMethodName = "existing")
    private ShoppingCartItem(ShoppingCartItemId id, ShoppingCartId shoppingCartId, ProductId productId,
                             ProductName productName, Money price, Quantity quantity, Boolean available,
                             Money totalAmount) {
        this.setId(id);
        this.setShoppingCartId(shoppingCartId);
        this.setProductId(productId);
        this.setProductName(productName);
        this.setPrice(price);
        this.setQuantity(quantity);
        this.setAvailable(available);
        this.setTotalAmount(totalAmount);
    }

    /** Package-private: changing an item directly would leave the totals of its {@link ShoppingCart} outdated. */
    void refresh(Product product) {
        Objects.requireNonNull(product, VALIDATION_ERROR_PRODUCT_IS_NULL);
        if (!this.productId().equals(product.id())) {
            throw new ShoppingCartItemIncompatibleProductException(this.id(), product.id());
        }
        this.setPrice(product.price());
        this.setProductName(product.name());
        this.setAvailable(product.inStock());
        this.recalculateTotals();
    }

    /** Package-private for the same reason as {@link #refresh}. */
    void changeQuantity(Quantity quantity) {
        this.setQuantity(quantity);
        this.recalculateTotals();
    }

    private void recalculateTotals() {
        this.setTotalAmount(this.price().multiply(this.quantity()));
    }

    public ShoppingCartItemId id() {
        return id;
    }

    public ShoppingCartId shoppingCartId() {
        return shoppingCartId;
    }

    public ProductId productId() {
        return productId;
    }

    public ProductName productName() {
        return productName;
    }

    public Money price() {
        return price;
    }

    public Quantity quantity() {
        return quantity;
    }

    public Boolean isAvailable() {
        return available;
    }

    public Money totalAmount() {
        return totalAmount;
    }

    private void setId(ShoppingCartItemId id) {
        Objects.requireNonNull(id, VALIDATION_ERROR_ID_IS_NULL);
        this.id = id;
    }

    private void setShoppingCartId(ShoppingCartId shoppingCartId) {
        Objects.requireNonNull(shoppingCartId, VALIDATION_ERROR_SHOPPING_CART_ID_IS_NULL);
        this.shoppingCartId = shoppingCartId;
    }

    private void setProductId(ProductId productId) {
        Objects.requireNonNull(productId, VALIDATION_ERROR_PRODUCT_ID_IS_NULL);
        this.productId = productId;
    }

    private void setProductName(ProductName productName) {
        Objects.requireNonNull(productName, VALIDATION_ERROR_PRODUCT_NAME_IS_NULL);
        this.productName = productName;
    }

    private void setPrice(Money price) {
        Objects.requireNonNull(price, VALIDATION_ERROR_PRICE_IS_NULL);
        this.price = price;
    }

    private void setQuantity(Quantity quantity) {
        Objects.requireNonNull(quantity, VALIDATION_ERROR_QUANTITY_IS_NULL);
        if (quantity.compareTo(Quantity.ZERO) <= 0) {
            throw new IllegalArgumentException(VALIDATION_ERROR_QUANTITY_MUST_BE_POSITIVE);
        }
        this.quantity = quantity;
    }

    private void setAvailable(Boolean available) {
        Objects.requireNonNull(available, VALIDATION_ERROR_AVAILABLE_IS_NULL);
        this.available = available;
    }

    private void setTotalAmount(Money totalAmount) {
        Objects.requireNonNull(totalAmount, VALIDATION_ERROR_TOTAL_AMOUNT_IS_NULL);
        this.totalAmount = totalAmount;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ShoppingCartItem that = (ShoppingCartItem) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
