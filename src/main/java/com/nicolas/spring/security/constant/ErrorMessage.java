package com.nicolas.spring.security.constant;

public class ErrorMessage {

    private ErrorMessage () {}

    public final static String EMAIL_NOT_FOUND = "Email '%s' not found";

    public final static String JWT_IS_INVALID = "The token is invalid or expired";

    public final static String ELEMENT_NOT_FOUND = "Element not found";

    public final static String PERSON_NOT_FOUND = "Person not found";

    public final static String BAD_CREDENTIALS = "The user do not exist or the password is invalid";

    public final static String ROLE_NOT_FOUND = "Role not found";

    public final static String USER_NOT_FOUND = "User not found";

    public final static String REFRESH_TOKEN_NOT_FOUND = "Refresh token not found";

    public final static String REFRESH_TOKEN_INVALID = "Refresh token is invalid or expired";

    public final static String JWT_CREATION_INTERRUPTED = "Token creation interrupted due an error";

    public final static String FIELDS_ARE_INVALID = "Some fields are invalid";

    public final static String EMAIL_ALREADY_IN_USE = "Email already in use";

    public final static String REFRESH_TOKEN_EXPIRED = "Refresh token is expired";

    public final static String REFRESH_TOKEN_REVOKED = "Refresh token is revoked";

    public final static String ALL_REFRESH_TOKENS_REVOKED = "All refresh tokens have revoked. Please, sign in again";

    public final static String FIELD_NOT_BLANK = "The field can not be null or blank";

    public final static String PASSWORD_VALID_LENGTH = "Password length must be between 10 and 20";

    public final static String EMAIL_VALID_LENGTH = "Email length must be between 10 and 100";

    public final static String NAME_VALID_LENGTH = "Name / Last name length must be between 5 and 50";

    public final static String FIELD_POSITIVE = "Field must be a positive number";

    public final static String VALID_MAX_AGE = "The maximum age is 90";

    public final static String VALID_MIN_AGE = "The minimum age is 16";

    public final static String VALID_EMAIL = "The email must be valid (example: usermail@mail.com)";


}
