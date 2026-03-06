package com.nicolas.spring.security.exception;

public class IllegalRegisterException extends RuntimeException {

    public IllegalRegisterException(String message) {
        super(message);
    }
}
