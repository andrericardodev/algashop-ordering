package com.algashop.ordering.domain.model.exception;

public final class ErrorMessages {

    private ErrorMessages() {}

    public static final String VALIDATION_ERROR_ID_IS_NULL = "Id cannot be null";

    public static final String VALIDATION_ERROR_BIRTHDATE_IS_NULL = "BirthDate cannot be null";
    public static final String VALIDATION_ERROR_BIRTHDATE_MUST_BE_IN_PAST = "BirthDate must be a past date";

    public static final String VALIDATION_ERROR_FULLNAME_IS_NULL = "FullName cannot be null";
    public static final String VALIDATION_ERROR_FIRST_NAME_IS_NULL = "FirstName cannot be null";
    public static final String VALIDATION_ERROR_FIRST_NAME_IS_BLANK = "FirstName cannot be blank";
    public static final String VALIDATION_ERROR_LAST_NAME_IS_NULL = "LastName cannot be null";
    public static final String VALIDATION_ERROR_LAST_NAME_IS_BLANK = "LastName cannot be blank";

    public static final String VALIDATION_ERROR_EMAIL_IS_NULL = "Email cannot be null";
    public static final String VALIDATION_ERROR_EMAIL_IS_INVALID = "Email is invalid";

    public static final String VALIDATION_ERROR_PHONE_IS_NULL = "Phone cannot be null";
    public static final String VALIDATION_ERROR_PHONE_IS_BLANK = "Phone cannot be blank";

    public static final String VALIDATION_ERROR_DOCUMENT_IS_NULL = "Document cannot be null";
    public static final String VALIDATION_ERROR_DOCUMENT_IS_BLANK = "Document cannot be blank";

    public static final String VALIDATION_ERROR_ARCHIVED_IS_NULL = "Archived cannot be null";

    public static final String VALIDATION_ERROR_REGISTERED_AT_IS_NULL = "RegisteredAt cannot be null";

    public static final String VALIDATION_ERROR_LOYALTY_POINTS_IS_NULL = "LoyaltyPoints cannot be null";
    public static final String VALIDATION_ERROR_LOYALTY_POINTS_CANNOT_BE_NEGATIVE = "LoyaltyPoints cannot be negative";
    public static final String VALIDATION_ERROR_LOYALTY_POINTS_MUST_BE_POSITIVE = "LoyaltyPoints must be positive";

    public static final String VALIDATION_ERROR_ADDRESS_IS_NULL = "Address cannot be null";
    public static final String VALIDATION_ERROR_STREET_IS_NULL = "Street cannot be null";
    public static final String VALIDATION_ERROR_STREET_IS_BLANK = "Street cannot be blank";
    public static final String VALIDATION_ERROR_NUMBER_IS_NULL = "Number cannot be null";
    public static final String VALIDATION_ERROR_NUMBER_IS_BLANK = "Number cannot be blank";
    public static final String VALIDATION_ERROR_NEIGHBORHOOD_IS_NULL = "Neighborhood cannot be null";
    public static final String VALIDATION_ERROR_NEIGHBORHOOD_IS_BLANK = "Neighborhood cannot be blank";
    public static final String VALIDATION_ERROR_CITY_IS_NULL = "City cannot be null";
    public static final String VALIDATION_ERROR_CITY_IS_BLANK = "City cannot be blank";
    public static final String VALIDATION_ERROR_STATE_IS_NULL = "State cannot be null";
    public static final String VALIDATION_ERROR_STATE_IS_BLANK = "State cannot be blank";

    public static final String VALIDATION_ERROR_ZIP_CODE_IS_NULL = "ZipCode cannot be null";
    public static final String VALIDATION_ERROR_ZIP_CODE_IS_INVALID = "ZipCode must have exactly 5 digits";

    public static final String VALIDATION_ERROR_MONEY_IS_NULL = "Money cannot be null";
    public static final String VALIDATION_ERROR_MONEY_CANNOT_BE_NEGATIVE = "Money cannot be negative";
    public static final String VALIDATION_ERROR_MONEY_CANNOT_BE_DIVIDED_BY_ZERO = "Money cannot be divided by zero";

    public static final String VALIDATION_ERROR_QUANTITY_IS_NULL = "Quantity cannot be null";
    public static final String VALIDATION_ERROR_QUANTITY_CANNOT_BE_NEGATIVE = "Quantity cannot be negative";
    public static final String VALIDATION_ERROR_QUANTITY_MUST_BE_POSITIVE = "Quantity must be positive";

    public static final String VALIDATION_ERROR_PRODUCT_IS_NULL = "Product cannot be null";
    public static final String VALIDATION_ERROR_PRODUCT_ID_IS_NULL = "ProductId cannot be null";
    public static final String VALIDATION_ERROR_PRODUCT_NAME_IS_NULL = "ProductName cannot be null";
    public static final String VALIDATION_ERROR_PRODUCT_NAME_IS_BLANK = "ProductName cannot be blank";
    public static final String VALIDATION_ERROR_IN_STOCK_IS_NULL = "InStock cannot be null";
    public static final String VALIDATION_ERROR_PRICE_IS_NULL = "Price cannot be null";

    public static final String VALIDATION_ERROR_ORDER_ID_IS_NULL = "OrderId cannot be null";
    public static final String VALIDATION_ERROR_CUSTOMER_ID_IS_NULL = "CustomerId cannot be null";
    public static final String VALIDATION_ERROR_TOTAL_AMOUNT_IS_NULL = "TotalAmount cannot be null";
    public static final String VALIDATION_ERROR_TOTAL_ITEMS_IS_NULL = "TotalItems cannot be null";
    public static final String VALIDATION_ERROR_SHIPPING_COST_IS_NULL = "ShippingCost cannot be null";
    public static final String VALIDATION_ERROR_SHIPPING_IS_NULL = "Shipping cannot be null";
    public static final String VALIDATION_ERROR_RECIPIENT_IS_NULL = "Recipient cannot be null";
    public static final String VALIDATION_ERROR_BILLING_IS_NULL = "Billing cannot be null";
    public static final String VALIDATION_ERROR_PAYMENT_METHOD_IS_NULL = "PaymentMethod cannot be null";
    public static final String VALIDATION_ERROR_ORDER_STATUS_IS_NULL = "OrderStatus cannot be null";
    public static final String VALIDATION_ERROR_ORDER_ITEMS_IS_NULL = "OrderItems cannot be null";
    public static final String VALIDATION_ERROR_EXPECTED_DELIVERY_DATE_IS_NULL = "ExpectedDeliveryDate cannot be null";
    public static final String VALIDATION_ERROR_EXPECTED_DELIVERY_DATE_IN_PAST =
            "ExpectedDeliveryDate cannot be in the past";

    public static final String VALIDATION_ERROR_SHOPPING_CART_ID_IS_NULL = "ShoppingCartId cannot be null";
    public static final String VALIDATION_ERROR_SHOPPING_CART_ITEM_ID_IS_NULL = "ShoppingCartItemId cannot be null";
    public static final String VALIDATION_ERROR_SHOPPING_CART_ITEMS_IS_NULL = "ShoppingCartItems cannot be null";
    public static final String VALIDATION_ERROR_CREATED_AT_IS_NULL = "CreatedAt cannot be null";
    public static final String VALIDATION_ERROR_AVAILABLE_IS_NULL = "Available cannot be null";

    public static final String ERROR_CUSTOMER_ARCHIVED = "Customer is archived and cannot be changed";

    public static final String ERROR_PRODUCT_OUT_OF_STOCK = "Product %s is out of stock";

    public static final String ERROR_ORDER_STATUS_CANNOT_BE_CHANGED =
            "Order %s status cannot be changed from %s to %s";
    public static final String ERROR_ORDER_CANNOT_BE_EDITED = "Order %s with status %s cannot be edited";
    public static final String ERROR_ORDER_DOES_NOT_CONTAIN_ORDER_ITEM = "Order %s does not contain item %s";
    public static final String ERROR_ORDER_WITHOUT_ITEMS = "Order %s cannot be placed without items";
    public static final String ERROR_ORDER_WITHOUT_SHIPPING = "Order %s cannot be placed without shipping";
    public static final String ERROR_ORDER_WITHOUT_BILLING = "Order %s cannot be placed without billing";
    public static final String ERROR_ORDER_WITHOUT_PAYMENT_METHOD =
            "Order %s cannot be placed without payment method";
    public static final String ERROR_ORDER_WITH_EXPECTED_DELIVERY_DATE_IN_PAST =
            "Order %s cannot be placed with an expected delivery date in the past";

    public static final String ERROR_SHOPPING_CART_DOES_NOT_CONTAIN_ITEM = "Shopping cart %s does not contain item %s";
    public static final String ERROR_SHOPPING_CART_DOES_NOT_CONTAIN_PRODUCT =
            "Shopping cart %s does not contain product %s";
    public static final String ERROR_SHOPPING_CART_ITEM_INCOMPATIBLE_PRODUCT =
            "Shopping cart item %s is not compatible with product %s";

}
