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

    public static final String ERROR_CUSTOMER_ARCHIVED = "Customer is archived and cannot be changed";

}
