package com.felipe.spring_technical_review.infrastructure.adapter.in.web;


import com.felipe.spring_technical_review.domain.exception.ProductNotFoundException;
import com.felipe.spring_technical_review.domain.exception.ProductServiceUnavailableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
    }

    @Test
    void shouldHandleProductNotFoundException() {
        // Given
        ProductNotFoundException exception = new ProductNotFoundException("123");

        // When
        ResponseEntity<Map<String, Object>> response =
                exceptionHandler.handleProductNotFound(exception);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("status")).isEqualTo(404);
        assertThat(response.getBody().get("productId")).isEqualTo("123");
    }

    @Test
    void shouldHandleProductServiceUnavailableException() {
        // Given
        ProductServiceUnavailableException exception =
                new ProductServiceUnavailableException("Service down");

        // When
        ResponseEntity<Map<String, Object>> response =
                exceptionHandler.handleServiceUnavailable(exception);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("status")).isEqualTo(503);
        assertThat(response.getBody().get("message")).isEqualTo("Service down");
    }

    @Test
    void shouldHandleWebClientNotFound() {
        // Given
        WebClientResponseException.NotFound exception =
                (WebClientResponseException.NotFound) WebClientResponseException.NotFound.create(
                        HttpStatus.NOT_FOUND.value(),
                        "Not Found",
                        HttpHeaders.EMPTY,
                        new byte[0],
                        StandardCharsets.UTF_8
                );

        // When
        ResponseEntity<Map<String, Object>> response =
                exceptionHandler.handleWebClientNotFound(exception);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("message")).isEqualTo("Product not found");
    }

    @Test
    void shouldHandleGenericException() {
        // Given
        Exception exception = new RuntimeException("Unexpected error");

        // When
        ResponseEntity<Map<String, Object>> response =
                exceptionHandler.handleGenericException(exception);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("status")).isEqualTo(500);
    }
}
