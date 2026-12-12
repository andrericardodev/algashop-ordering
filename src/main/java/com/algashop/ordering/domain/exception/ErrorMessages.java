package com.algashop.ordering.domain.exception;

public final class ErrorMessages {

    private ErrorMessages() {}

    public static final String VALIDATION_ERROR_ID_IS_NULL = "Id cannot be null";

    public static final String VALIDATION_ERROR_BIRTHDATE_IS_NULL = "BirthDate cannot be null";
    public static final String VALIDATION_ERROR_BIRTHDATE_MUST_IN_PAST = "BirthDate must be a past date";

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

    public static final String VALIDATION_ERROR_PRODUCT_ID_IS_NULL = "ProductId cannot be null";
    public static final String VALIDATION_ERROR_PRODUCT_NAME_IS_NULL = "ProductName cannot be null";
    public static final String VALIDATION_ERROR_PRODUCT_NAME_IS_BLANK = "ProductName cannot be blank";
    public static final String VALIDATION_ERROR_IN_STOCK_IS_NULL = "InStock cannot be null";
    public static final String VALIDATION_ERROR_PRICE_IS_NULL = "Price cannot be null";

    public static final String ERROR_CUSTOMER_ARCHIVED = "Customer is archived and cannot be changed";

    public static final String ERROR_PRODUCT_OUT_OF_STOCK = "Product %s is out of stock";

}
