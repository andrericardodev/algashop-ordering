package com.algashop.ordering.domain.entity;

import com.algashop.ordering.domain.exception.OrderCannotBePlacedException;
import com.algashop.ordering.domain.exception.OrderItemNotFoundException;
import com.algashop.ordering.domain.exception.OrderNotEditableException;
import com.algashop.ordering.domain.exception.OrderStatusCannotBeChangedException;
import com.algashop.ordering.domain.exception.ProductOutOfStockException;
import com.algashop.ordering.domain.valueobject.Money;
import com.algashop.ordering.domain.valueobject.id.OrderId;
import com.algashop.ordering.domain.valueobject.id.OrderItemId;
import com.algashop.ordering.domain.valueobject.Product;
import com.algashop.ordering.domain.valueobject.ProductName;
import com.algashop.ordering.domain.valueobject.Quantity;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Stream;

import static com.algashop.ordering.domain.entity.OrderTestDataBuilder.*;
import static com.algashop.ordering.domain.exception.ErrorMessages.*;
import static com.algashop.ordering.domain.valueobject.ProductTestDataBuilder.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class OrderTest {

    @Nested
    class Creation {

        @Test
        void shouldCreateEmptyDraft() {
            Order order = Order.draft(CUSTOMER_ID);

            assertThat(order.id()).isNotNull();
            assertThat(order.customerId()).isEqualTo(CUSTOMER_ID);
            assertThat(order.isDraft()).isTrue();
            assertThat(order.totalAmount()).isEqualTo(Money.ZERO);
            assertThat(order.shippingCost()).isEqualTo(Money.ZERO);
            assertThat(order.totalItems()).isEqualTo(Quantity.ZERO);
            assertThat(order.items()).isEmpty();
            assertThat(order.shipping()).isNull();
            assertThat(order.billing()).isNull();
            assertThat(order.paymentMethod()).isNull();
            assertThat(order.expectedDeliveryDate()).isNull();
            assertThat(order.placedAt()).isNull();
            assertThat(order.paidAt()).isNull();
            assertThat(order.readyAt()).isNull();
            assertThat(order.canceledAt()).isNull();
        }

        @Test
        void shouldRestoreExistingOrderKeepingAllValues() {
            OrderItem item = brandNewItem().build();
            Money informedTotal = new Money("999.99");
            Quantity informedItems = new Quantity(7);

            Order order = existingOrder(OrderStatus.READY)
                    .canceledAt(CANCELED_AT)
                    .totalAmount(informedTotal)
                    .totalItems(informedItems)
                    .items(List.of(item))
                    .build();

            assertThat(order.id()).isEqualTo(ORDER_ID);
            assertThat(order.customerId()).isEqualTo(CUSTOMER_ID);
            assertThat(order.totalAmount()).isEqualTo(informedTotal);
            assertThat(order.shippingCost()).isEqualTo(SHIPPING_COST);
            assertThat(order.totalItems()).isEqualTo(informedItems);
            assertThat(order.placedAt()).isEqualTo(PLACED_AT);
            assertThat(order.paidAt()).isEqualTo(PAID_AT);
            assertThat(order.readyAt()).isEqualTo(READY_AT);
            assertThat(order.canceledAt()).isEqualTo(CANCELED_AT);
            assertThat(order.expectedDeliveryDate()).isEqualTo(PAST_DELIVERY_DATE);
            assertThat(order.shipping()).isEqualTo(SHIPPING);
            assertThat(order.billing()).isEqualTo(BILLING);
            assertThat(order.paymentMethod()).isEqualTo(PaymentMethod.CREDIT_CARD);
            assertThat(order.status()).isEqualTo(OrderStatus.READY);
            assertThat(order.items()).containsExactly(item);
        }

        @Test
        void shouldFailToCreateDraftWithoutCustomer() {
            assertThatExceptionOfType(NullPointerException.class)
                    .isThrownBy(() -> Order.draft(null))
                    .withMessage(VALIDATION_ERROR_CUSTOMER_ID_IS_NULL);
        }

        @ParameterizedTest
        @MethodSource("ordersMissingRequiredValue")
        void shouldFailToRestoreWithoutRequiredValue(Order.ExistingOrderBuilder builder, String message) {
            assertThatExceptionOfType(NullPointerException.class)
                    .isThrownBy(builder::build)
                    .withMessage(message);
        }

        static Stream<Arguments> ordersMissingRequiredValue() {
            return Stream.of(
                    arguments(existingOrder().id(null), VALIDATION_ERROR_ID_IS_NULL),
                    arguments(existingOrder().customerId(null), VALIDATION_ERROR_CUSTOMER_ID_IS_NULL),
                    arguments(existingOrder().totalAmount(null), VALIDATION_ERROR_TOTAL_AMOUNT_IS_NULL),
                    arguments(existingOrder().shippingCost(null), VALIDATION_ERROR_SHIPPING_COST_IS_NULL),
                    arguments(existingOrder().totalItems(null), VALIDATION_ERROR_TOTAL_ITEMS_IS_NULL),
                    arguments(existingOrder().status(null), VALIDATION_ERROR_ORDER_STATUS_IS_NULL),
                    arguments(existingOrder().items(null), VALIDATION_ERROR_ORDER_ITEMS_IS_NULL));
        }

        @Test
        void shouldCompareById() {
            OrderId id = new OrderId();
            Order order = existingOrder().id(id).build();

            assertThat(order).isEqualTo(existingOrder(OrderStatus.PAID).id(id).build())
                    .hasSameHashCodeAs(existingOrder().id(id).build())
                    .isNotEqualTo(Order.draft(CUSTOMER_ID))
                    .isNotEqualTo(null);
        }
    }

    @Nested
    class Editing {

        @Test
        void shouldAddItemsAndRecalculateTotals() {
            Order order = completeDraft();

            order.addItem(cheapProduct().build(), new Quantity(3));

            assertThat(order.items()).hasSize(2);
            assertThat(order.totalItems()).isEqualTo(new Quantity(5));
            assertThat(order.totalAmount()).isEqualTo(new Money("246.00"));
        }

        @Test
        void shouldIncreaseQuantityWhenProductIsAlreadyInOrder() {
            Order order = completeDraft();
            OrderItemId itemId = order.items().get(0).id();

            order.addItem(validProduct().build(), new Quantity(3));

            assertThat(order.items()).singleElement().satisfies(item -> {
                assertThat(item.id()).isEqualTo(itemId);
                assertThat(item.quantity()).isEqualTo(new Quantity(5));
                assertThat(item.totalAmount()).isEqualTo(new Money("502.50"));
            });
            assertThat(order.totalItems()).isEqualTo(new Quantity(5));
            assertThat(order.totalAmount()).isEqualTo(new Money("517.50"));
        }

        @Test
        void shouldUseLatestProductDataWhenProductIsAlreadyInOrder() {
            Order order = completeDraft();
            ProductName newName = new ProductName("Notebook Pro");
            Money newPrice = new Money("90.00");

            order.addItem(validProduct().name(newName).price(newPrice).build(), new Quantity(1));

            assertThat(order.items()).singleElement().satisfies(item -> {
                assertThat(item.productName()).isEqualTo(newName);
                assertThat(item.price()).isEqualTo(newPrice);
                assertThat(item.totalAmount()).isEqualTo(new Money("270.00"));
            });
            assertThat(order.totalAmount()).isEqualTo(new Money("285.00"));
        }

        @Test
        void shouldFailAndKeepItemWhenAddingInvalidQuantityOfProductAlreadyInOrder() {
            Order order = completeDraft();
            Product repriced = validProduct().price(new Money("90.00")).build();

            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy(() -> order.addItem(repriced, Quantity.ZERO))
                    .withMessage(VALIDATION_ERROR_QUANTITY_MUST_BE_POSITIVE);
            assertThatExceptionOfType(NullPointerException.class)
                    .isThrownBy(() -> order.addItem(repriced, null))
                    .withMessage(VALIDATION_ERROR_QUANTITY_IS_NULL);

            assertThat(order.items()).singleElement().satisfies(item -> {
                assertThat(item.quantity()).isEqualTo(QUANTITY);
                assertThat(item.price()).isEqualTo(PRICE);
            });
            assertThat(order.totalAmount()).isEqualTo(TOTAL_AMOUNT);
        }

        @Test
        void shouldCopyProductDataToItem() {
            Order order = Order.draft(CUSTOMER_ID);

            order.addItem(validProduct().build(), QUANTITY);

            OrderItem item = order.items().get(0);
            assertThat(item.orderId()).isEqualTo(order.id());
            assertThat(item.productId()).isEqualTo(PRODUCT_ID);
            assertThat(item.productName()).isEqualTo(PRODUCT_NAME);
            assertThat(item.price()).isEqualTo(PRICE);
            assertThat(item.quantity()).isEqualTo(QUANTITY);
        }

        @Test
        void shouldNotAddInvalidItem() {
            Order order = Order.draft(CUSTOMER_ID);
            Product outOfStock = outOfStockProduct().build();

            assertThatExceptionOfType(ProductOutOfStockException.class)
                    .isThrownBy(() -> order.addItem(outOfStock, QUANTITY))
                    .withMessage(ERROR_PRODUCT_OUT_OF_STOCK, PRODUCT_ID);
            assertThatExceptionOfType(NullPointerException.class)
                    .isThrownBy(() -> order.addItem(null, QUANTITY))
                    .withMessage(VALIDATION_ERROR_PRODUCT_IS_NULL);
            assertThatExceptionOfType(NullPointerException.class)
                    .isThrownBy(() -> order.addItem(validProduct().build(), null))
                    .withMessage(VALIDATION_ERROR_QUANTITY_IS_NULL);
            assertThat(order.items()).isEmpty();
            assertThat(order.totalAmount()).isEqualTo(Money.ZERO);
        }

        @Test
        void shouldRemoveOnlyGivenItemAndRecalculateTotals() {
            Order order = completeDraft();
            order.addItem(cheapProduct().build(), new Quantity(3));
            OrderItem first = order.items().get(0);
            OrderItem second = order.items().get(1);

            order.removeItem(first.id());

            assertThat(order.items()).containsExactly(second);
            assertThat(order.totalItems()).isEqualTo(new Quantity(3));
            assertThat(order.totalAmount()).isEqualTo(new Money("45.00"));
        }

        @Test
        void shouldKeepOnlyShippingCostWhenLastItemIsRemoved() {
            Order order = completeDraft();

            order.removeItem(order.items().get(0).id());

            assertThat(order.items()).isEmpty();
            assertThat(order.totalItems()).isEqualTo(Quantity.ZERO);
            assertThat(order.totalAmount()).isEqualTo(SHIPPING_COST);
        }

        @Test
        void shouldKeepStateWhenItemToRemoveIsInvalid() {
            Order order = completeDraft();
            OrderItemId unknownId = new OrderItemId();

            assertThatExceptionOfType(OrderItemNotFoundException.class)
                    .isThrownBy(() -> order.removeItem(unknownId))
                    .withMessage(ERROR_ORDER_ITEM_NOT_FOUND, order.id(), unknownId);
            assertThatExceptionOfType(NullPointerException.class)
                    .isThrownBy(() -> order.removeItem(null))
                    .withMessage(VALIDATION_ERROR_ID_IS_NULL);
            assertThat(order.items()).hasSize(1);
        }

        @Test
        void shouldChangeOnlyGivenItemQuantityAndRecalculateTotals() {
            Order order = completeDraft();
            order.addItem(cheapProduct().build(), new Quantity(3));
            OrderItem first = order.items().get(0);
            OrderItem second = order.items().get(1);

            order.changeItemQuantity(second.id(), new Quantity(5));

            assertThat(first.quantity()).isEqualTo(QUANTITY);
            assertThat(second.quantity()).isEqualTo(new Quantity(5));
            assertThat(second.totalAmount()).isEqualTo(new Money("50.00"));
            assertThat(order.totalItems()).isEqualTo(new Quantity(7));
            assertThat(order.totalAmount()).isEqualTo(new Money("266.00"));
        }

        @Test
        void shouldKeepStateWhenItemQuantityChangeIsInvalid() {
            Order order = completeDraft();
            OrderItemId itemId = order.items().get(0).id();
            OrderItemId unknownId = new OrderItemId();

            assertThatExceptionOfType(OrderItemNotFoundException.class)
                    .isThrownBy(() -> order.changeItemQuantity(unknownId, QUANTITY))
                    .withMessage(ERROR_ORDER_ITEM_NOT_FOUND, order.id(), unknownId);
            assertThatExceptionOfType(NullPointerException.class)
                    .isThrownBy(() -> order.changeItemQuantity(null, QUANTITY))
                    .withMessage(VALIDATION_ERROR_ID_IS_NULL);
            assertThatExceptionOfType(NullPointerException.class)
                    .isThrownBy(() -> order.changeItemQuantity(itemId, null))
                    .withMessage(VALIDATION_ERROR_QUANTITY_IS_NULL);
            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy(() -> order.changeItemQuantity(itemId, Quantity.ZERO))
                    .withMessage(VALIDATION_ERROR_QUANTITY_MUST_BE_POSITIVE);
            assertThat(order.totalItems()).isEqualTo(QUANTITY);
            assertThat(order.totalAmount()).isEqualTo(TOTAL_AMOUNT);
        }

        @Test
        void shouldReplaceShippingAndItsCostInTotal() {
            Order order = completeDraft();
            LocalDate newDate = tomorrow().plusDays(1);

            order.changeShipping(OTHER_SHIPPING, new Money("20.00"), newDate);

            assertThat(order.shipping()).isEqualTo(OTHER_SHIPPING);
            assertThat(order.shippingCost()).isEqualTo(new Money("20.00"));
            assertThat(order.expectedDeliveryDate()).isEqualTo(newDate);
            assertThat(order.totalAmount()).isEqualTo(new Money("221.00"));
        }

        @Test
        void shouldAllowDeliveryToday() {
            Order order = completeDraft();
            LocalDate today = today();

            order.changeShipping(SHIPPING, SHIPPING_COST, today);

            assertThat(order.expectedDeliveryDate()).isEqualTo(today);
        }

        @Test
        void shouldReplaceBilling() {
            Order order = completeDraft();

            order.changeBilling(OTHER_BILLING);

            assertThat(order.billing()).isEqualTo(OTHER_BILLING);
        }

        @Test
        void shouldChangePaymentMethod() {
            Order order = completeDraft();

            order.changePaymentMethod(PaymentMethod.GATEWAY_BALANCE);

            assertThat(order.paymentMethod()).isEqualTo(PaymentMethod.GATEWAY_BALANCE);
        }

        @Test
        void shouldKeepPaymentMethodWhenNewOneIsNull() {
            Order order = completeDraft();

            assertThatExceptionOfType(NullPointerException.class)
                    .isThrownBy(() -> order.changePaymentMethod(null))
                    .withMessage(VALIDATION_ERROR_PAYMENT_METHOD_IS_NULL);
            assertThat(order.paymentMethod()).isEqualTo(PaymentMethod.CREDIT_CARD);
        }

        @Test
        void shouldKeepBillingWhenNewOneIsNull() {
            Order order = completeDraft();

            assertThatExceptionOfType(NullPointerException.class)
                    .isThrownBy(() -> order.changeBilling(null))
                    .withMessage(VALIDATION_ERROR_BILLING_INFO_IS_NULL);
            assertThat(order.billing()).isEqualTo(BILLING);
        }

        @Test
        void shouldKeepStateWhenShippingIsInvalid() {
            Order order = completeDraft();
            LocalDate currentDate = order.expectedDeliveryDate();
            Money newCost = new Money("20.00");
            LocalDate yesterday = today().minusDays(1);

            assertThatExceptionOfType(NullPointerException.class)
                    .isThrownBy(() -> order.changeShipping(null, newCost, tomorrow()))
                    .withMessage(VALIDATION_ERROR_SHIPPING_INFO_IS_NULL);
            assertThatExceptionOfType(NullPointerException.class)
                    .isThrownBy(() -> order.changeShipping(OTHER_SHIPPING, null, tomorrow()))
                    .withMessage(VALIDATION_ERROR_SHIPPING_COST_IS_NULL);
            assertThatExceptionOfType(NullPointerException.class)
                    .isThrownBy(() -> order.changeShipping(OTHER_SHIPPING, newCost, null))
                    .withMessage(VALIDATION_ERROR_EXPECTED_DELIVERY_DATE_IS_NULL);
            assertThatExceptionOfType(IllegalArgumentException.class)
                    .isThrownBy(() -> order.changeShipping(OTHER_SHIPPING, newCost, yesterday))
                    .withMessage(VALIDATION_ERROR_EXPECTED_DELIVERY_DATE_IN_PAST);
            assertThat(order.shipping()).isEqualTo(SHIPPING);
            assertThat(order.shippingCost()).isEqualTo(SHIPPING_COST);
            assertThat(order.expectedDeliveryDate()).isEqualTo(currentDate);
            assertThat(order.totalAmount()).isEqualTo(TOTAL_AMOUNT);
        }

        @Test
        void shouldNotExposeMutableItems() {
            List<OrderItem> items = completeDraft().items();

            assertThatExceptionOfType(UnsupportedOperationException.class).isThrownBy(items::clear);
        }

        @ParameterizedTest
        @EnumSource(value = OrderStatus.class, mode = EnumSource.Mode.EXCLUDE, names = "DRAFT")
        void shouldNotBeEditableOutsideDraft(OrderStatus status) {
            Order order = existingOrder(status).build();
            OrderItemId itemId = order.items().get(0).id();

            assertThatExceptionOfType(OrderNotEditableException.class)
                    .isThrownBy(() -> order.removeItem(itemId));
            assertThatExceptionOfType(OrderNotEditableException.class)
                    .isThrownBy(() -> order.changeItemQuantity(itemId, QUANTITY));
            assertThatExceptionOfType(OrderNotEditableException.class)
                    .isThrownBy(() -> order.addItem(validProduct().build(), QUANTITY))
                    .withMessage(ERROR_ORDER_NOT_EDITABLE, order.id(), status);
            assertThatExceptionOfType(OrderNotEditableException.class)
                    .isThrownBy(() -> order.changeBilling(BILLING));
            assertThatExceptionOfType(OrderNotEditableException.class)
                    .isThrownBy(() -> order.changePaymentMethod(PaymentMethod.GATEWAY_BALANCE));
            assertThatExceptionOfType(OrderNotEditableException.class)
                    .isThrownBy(() -> order.changeShipping(SHIPPING, SHIPPING_COST, tomorrow()));
        }
    }

    @Nested
    class Lifecycle {

        @Test
        void shouldGoFromDraftToReadyRecordingDates() {
            OffsetDateTime before = OffsetDateTime.now();
            Order order = completeDraft();

            order.place();
            assertThat(order.isPlaced()).isTrue();
            assertThat(order.isDraft()).isFalse();
            assertThat(order.placedAt()).isAfterOrEqualTo(before);

            order.markAsPaid();
            assertThat(order.isPaid()).isTrue();
            assertThat(order.isPlaced()).isFalse();
            assertThat(order.paidAt()).isAfterOrEqualTo(order.placedAt());

            order.markAsReady();
            assertThat(order.isReady()).isTrue();
            assertThat(order.isPaid()).isFalse();
            assertThat(order.readyAt()).isAfterOrEqualTo(order.paidAt());
            assertThat(order.canceledAt()).isNull();
        }

        @ParameterizedTest
        @EnumSource(value = OrderStatus.class, mode = EnumSource.Mode.EXCLUDE, names = "CANCELED")
        void shouldCancelFromAnyOtherStatus(OrderStatus status) {
            Order order = existingOrder(status).build();

            order.cancel();

            assertThat(order.isCanceled()).isTrue();
            assertThat(order.canceledAt()).isNotNull();
        }

        @Test
        void shouldRejectInvalidTransitionsKeepingState() {
            Order draft = completeDraft();
            Order canceled = existingOrder(OrderStatus.CANCELED).build();

            assertThatExceptionOfType(OrderStatusCannotBeChangedException.class)
                    .isThrownBy(draft::markAsPaid)
                    .withMessage(ERROR_ORDER_STATUS_CANNOT_BE_CHANGED, draft.id(), "DRAFT", "PAID");
            assertThatExceptionOfType(OrderStatusCannotBeChangedException.class).isThrownBy(draft::markAsReady);
            assertThatExceptionOfType(OrderStatusCannotBeChangedException.class).isThrownBy(canceled::place);
            assertThatExceptionOfType(OrderStatusCannotBeChangedException.class).isThrownBy(canceled::cancel);
            assertThat(draft.isDraft()).isTrue();
            assertThat(draft.paidAt()).isNull();
        }

        @Test
        void shouldCheckCompletenessBeforeStatusWhenPlacing() {
            Order order = Order.draft(CUSTOMER_ID);
            order.cancel();

            assertThatExceptionOfType(OrderCannotBePlacedException.class)
                    .isThrownBy(order::place)
                    .withMessage(ERROR_ORDER_WITHOUT_ITEMS, order.id());
            assertThat(order.isCanceled()).isTrue();
            assertThat(order.placedAt()).isNull();
        }

        @Test
        void shouldNotPlaceIncompleteOrder() {
            Order order = Order.draft(CUSTOMER_ID);

            assertThatExceptionOfType(OrderCannotBePlacedException.class)
                    .isThrownBy(order::place)
                    .withMessage(ERROR_ORDER_WITHOUT_ITEMS, order.id());

            order.addItem(validProduct().build(), QUANTITY);
            assertThatExceptionOfType(OrderCannotBePlacedException.class)
                    .isThrownBy(order::place)
                    .withMessage(ERROR_ORDER_WITHOUT_SHIPPING, order.id());

            order.changeShipping(SHIPPING, SHIPPING_COST, tomorrow());
            assertThatExceptionOfType(OrderCannotBePlacedException.class)
                    .isThrownBy(order::place)
                    .withMessage(ERROR_ORDER_WITHOUT_BILLING, order.id());

            order.changeBilling(BILLING);
            assertThatExceptionOfType(OrderCannotBePlacedException.class)
                    .isThrownBy(order::place)
                    .withMessage(ERROR_ORDER_WITHOUT_PAYMENT_METHOD, order.id());
            assertThat(order.isDraft()).isTrue();
            assertThat(order.placedAt()).isNull();
        }
    }
}
