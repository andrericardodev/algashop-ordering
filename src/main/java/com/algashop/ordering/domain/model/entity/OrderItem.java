package com.algashop.ordering.domain.model.entity;

import com.algashop.ordering.domain.model.valueobject.Money;
import com.algashop.ordering.domain.model.valueobject.id.OrderId;
import com.algashop.ordering.domain.model.valueobject.id.OrderItemId;
import com.algashop.ordering.domain.model.valueobject.id.ProductId;
import com.algashop.ordering.domain.model.valueobject.Product;
import com.algashop.ordering.domain.model.valueobject.ProductName;
import com.algashop.ordering.domain.model.valueobject.Quantity;
import lombok.Builder;

import java.util.Objects;

import static com.algashop.ordering.domain.model.exception.ErrorMessages.*;

public class OrderItem {
    private OrderItemId id;
    private OrderId orderId;
    private ProductId productId;
    private ProductName productName;
    private Money price;
    private Quantity quantity;
    private Money totalAmount;

    @Builder(builderClassName = "BrandNewOrderItemBuilder", builderMethodName = "brandNew")
    private static OrderItem createBrandNew(OrderId orderId, ProductId productId, ProductName productName, Money price,
                                            Quantity quantity) {
        Objects.requireNonNull(price, VALIDATION_ERROR_PRICE_IS_NULL);
        return new OrderItem(new OrderItemId(), orderId, productId, productName, price, quantity,
                price.multiply(quantity));
    }

    @Builder(builderClassName = "ExistingOrderItemBuilder", builderMethodName = "existing")
    private OrderItem(OrderItemId id, OrderId orderId, ProductId productId, ProductName productName, Money price,
                      Quantity quantity, Money totalAmount) {
        this.setId(id);
        this.setOrderId(orderId);
        this.setProductId(productId);
        this.setProductName(productName);
        this.setPrice(price);
        this.setQuantity(quantity);
        this.setTotalAmount(totalAmount);
    }

    /** Package-private: changing an item directly would leave the totals of its {@link Order} outdated. */
    void changeQuantity(Quantity quantity) {
        this.setQuantity(quantity);
        this.setTotalAmount(this.price().multiply(quantity));
    }

    /** Package-private for the same reason as {@link #changeQuantity}. */
    void increase(Product product, Quantity additionalQuantity) {
        verifyIfPositive(additionalQuantity);
        Quantity newQuantity = this.quantity().add(additionalQuantity);
        this.setProductName(product.name());
        this.setPrice(product.price());
        this.changeQuantity(newQuantity);
    }

    public OrderItemId id() {
        return id;
    }

    public OrderId orderId() {
        return orderId;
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

    public Money totalAmount() {
        return totalAmount;
    }

    private void setId(OrderItemId id) {
        Objects.requireNonNull(id, VALIDATION_ERROR_ID_IS_NULL);
        this.id = id;
    }

    private void setOrderId(OrderId orderId) {
        Objects.requireNonNull(orderId, VALIDATION_ERROR_ORDER_ID_IS_NULL);
        this.orderId = orderId;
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
        verifyIfPositive(quantity);
        this.quantity = quantity;
    }

    private static void verifyIfPositive(Quantity quantity) {
        Objects.requireNonNull(quantity, VALIDATION_ERROR_QUANTITY_IS_NULL);
        if (quantity.compareTo(Quantity.ZERO) <= 0) {
            throw new IllegalArgumentException(VALIDATION_ERROR_QUANTITY_MUST_BE_POSITIVE);
        }
    }

    private void setTotalAmount(Money totalAmount) {
        Objects.requireNonNull(totalAmount, VALIDATION_ERROR_TOTAL_AMOUNT_IS_NULL);
        this.totalAmount = totalAmount;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        OrderItem orderItem = (OrderItem) o;
        return Objects.equals(id, orderItem.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
