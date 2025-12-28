package com.lmutuku.starter.exception;

/**
 * Exception thrown when business logic validation fails.
 * Results in HTTP 400 Bad Request response.
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
