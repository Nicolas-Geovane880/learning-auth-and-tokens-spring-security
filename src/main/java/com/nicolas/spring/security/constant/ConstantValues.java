package com.nicolas.spring.security.constant;

public class ConstantValues {

    private ConstantValues () {}

    public final static int REFRESH_TOKEN_EXPIRES_IN_DAYS = 7;

    public final static int ACCESS_TOKEN_EXPIRES_IN_MINUTES = 10;

    public final static int PASSWORD_MAX_LENGTH = 20;

    public final static int PASSWORD_MIN_LENGTH = 10;

    public final static int EMAIL_MAX_LENGTH = 100;

    public final static int EMAIL_MIN_LENGTH = 10;

    public final static int NAME_MAX_LENGTH = 50;

    public final static int NAME_MIN_LENGTH = 5;

    public final static int AGE_MAX_VALUE = 90;

    public final static int AGE_MIN_VALUE = 16;

    public final static String EMAIL_REGEX = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$";
}
