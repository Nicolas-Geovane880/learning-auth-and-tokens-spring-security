package com.nicolas.spring.security.handler;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.mysql.cj.xdevapi.Collection;
import com.nicolas.spring.security.constant.ErrorMessage;
import com.nicolas.spring.security.exception.ElementNotFoundException;
import com.nicolas.spring.security.exception.IllegalRegisterException;
import com.nicolas.spring.security.exception.IllegalTokenException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalHandler {

    @ExceptionHandler (JWTVerificationException.class)
    public ResponseEntity<ExceptionResponse> handleJWTVerificationException (JWTVerificationException ex,
                                                                             WebRequest request) {

        ExceptionResponse details = ExceptionResponse.createExceptionDetails(HttpStatus.BAD_REQUEST.value(),
                ErrorMessage.JWT_IS_INVALID, request);

        return new ResponseEntity<>(details, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler (IllegalTokenException.class)
    public ResponseEntity<ExceptionResponse> handleIllegalTokenException (IllegalTokenException ex,
                                                                          WebRequest request) {

        ExceptionResponse details = ExceptionResponse.createExceptionDetails(HttpStatus.BAD_REQUEST.value(),
                ex.getMessage(), request);

        return new ResponseEntity<>(details, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler (UsernameNotFoundException.class)
    public ResponseEntity<ExceptionResponse> handleUsernameNotFoundException (UsernameNotFoundException ex,
                                                                              WebRequest request) {
        ExceptionResponse details = ExceptionResponse.createExceptionDetails(HttpStatus.BAD_REQUEST.value(),
                ex.getMessage(), request);

        return new ResponseEntity<>(details, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler (ElementNotFoundException.class)
    public ResponseEntity<ExceptionResponse> handleElementNotFoundException (ElementNotFoundException ex,
                                                                             WebRequest request) {
        ExceptionResponse details = ExceptionResponse.createExceptionDetails(HttpStatus.BAD_REQUEST.value(),
                ex.getMessage(), request);

        return new ResponseEntity<>(details, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler (BadCredentialsException.class)
    public ResponseEntity<ExceptionResponse> handleBadCredentialsException (BadCredentialsException ex,
                                                                            WebRequest request) {
        ExceptionResponse details = ExceptionResponse.createExceptionDetails(HttpStatus.BAD_REQUEST.value(),
                ErrorMessage.BAD_CREDENTIALS, request);

        return new ResponseEntity<>(details, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler (MethodArgumentNotValidException.class)
    public ResponseEntity<ExceptionResponse> handleMethodArgumentNotValidException (MethodArgumentNotValidException ex,
                                                                                    WebRequest request) {

        Map<String, List<String>> errors = ex.getFieldErrors().stream()
                .collect(Collectors.groupingBy(FieldError::getField,
                        Collectors.mapping(f -> f.getDefaultMessage() != null ? f.getDefaultMessage() : "No message", Collectors.toList())));

        ExceptionResponse details = ExceptionResponse.createExceptionDetails(HttpStatus.BAD_REQUEST.value(),
                ErrorMessage.FIELDS_ARE_INVALID, request, errors);

        return new ResponseEntity<>(details, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler (AuthorizationDeniedException.class)
    public ResponseEntity<ExceptionResponse> handleAuthorizationDeniedException (AuthorizationDeniedException ex,
                                                                                 WebRequest request) {
        ExceptionResponse details = ExceptionResponse.createExceptionDetails(HttpStatus.FORBIDDEN.value(),
                ex.getMessage(), request);

        return new ResponseEntity<>(details, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler (IllegalRegisterException.class)
    public ResponseEntity<ExceptionResponse> handleIllegalRegisterException (IllegalRegisterException ex,
                                                                                 WebRequest request) {
        ExceptionResponse details = ExceptionResponse.createExceptionDetails(HttpStatus.BAD_REQUEST.value(),
                ex.getMessage(), request);

        return new ResponseEntity<>(details, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler (HttpMessageNotReadableException.class)
    public ResponseEntity<ExceptionResponse> handleHttpMessageNotReadableException (HttpMessageNotReadableException ex,
                                                                                 WebRequest request) {
        ExceptionResponse details = ExceptionResponse.createExceptionDetails(HttpStatus.BAD_REQUEST.value(),
                ex.getMessage(), request);

        return new ResponseEntity<>(details, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler (Exception.class)
    public ResponseEntity<ExceptionResponse> handleException (Exception ex, WebRequest request) {
        ExceptionResponse details = ExceptionResponse.createExceptionDetails(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                ex.getMessage(), request);

        return new ResponseEntity<>(details, HttpStatus.INTERNAL_SERVER_ERROR);
    }

}
