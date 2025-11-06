package com.felipe.spring_technical_review.domain.exception;

import lombok.Getter;

/**
 * Domain exception thrown when a requested product does not exist.
 * Maps to HTTP 404 Not Found in the API layer.
 */
@Getter
public class ProductNotFoundException extends RuntimeException {
    private final String productId;

    public ProductNotFoundException(String productId) {
        super("Product not found: " + productId);
        this.productId = productId;
    }

}