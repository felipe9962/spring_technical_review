package com.felipe.spring_technical_review.domain.exception;

/**
 * Domain exception thrown when the external product service is unavailable.
 * Typically triggered by circuit breaker, timeouts, or connection pool saturation.
 * Maps to HTTP 503 Service Unavailable in the API layer.
 */
public class ProductServiceUnavailableException extends RuntimeException {
    public ProductServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }

    public ProductServiceUnavailableException(String message) {
        super(message);
    }
}
