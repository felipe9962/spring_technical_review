package com.felipe.spring_technical_review.application.service;

import com.felipe.api.model.ProductDetail;
import com.felipe.spring_technical_review.application.port.out.ProductProviderPort;
import com.felipe.spring_technical_review.domain.exception.ProductServiceUnavailableException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.TimeoutException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetSimilarProductsServiceTest {

    @Mock
    private ProductProviderPort productProvider;

    private GetSimilarProductsService service;

    @BeforeEach
    void setUp() {
        service = new GetSimilarProductsService(productProvider);
    }

    @Test
    void shouldReturnSimilarProductsInOrder() {
        // Given
        List<String> similarIds = List.of("1", "2", "3");
        when(productProvider.findSimilarIds("100")).thenReturn(similarIds);

        when(productProvider.getProductAsync("1"))
                .thenReturn(Mono.just(createProduct("1", "Product 1", 10.0)));
        when(productProvider.getProductAsync("2"))
                .thenReturn(Mono.just(createProduct("2", "Product 2", 20.0)));
        when(productProvider.getProductAsync("3"))
                .thenReturn(Mono.just(createProduct("3", "Product 3", 30.0)));

        // When
        List<ProductDetail> result = service.handle("100");

        // Then
        assertThat(result).hasSize(3);
        assertThat(result.get(0).getId()).isEqualTo("1");
        assertThat(result.get(1).getId()).isEqualTo("2");
        assertThat(result.get(2).getId()).isEqualTo("3");
    }

    @Test
    void shouldReturnEmptyListWhenNoSimilarProducts() {
        // Given
        when(productProvider.findSimilarIds("100")).thenReturn(List.of());

        // When
        List<ProductDetail> result = service.handle("100");

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void shouldHandleNullProductsGracefully() {
        // Given
        when(productProvider.findSimilarIds("100")).thenReturn(List.of("1", "2"));
        when(productProvider.getProductAsync(anyString())).thenReturn(Mono.empty());

        // When
        List<ProductDetail> result = service.handle("100");

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void shouldHandleCircuitBreakerOpen() {
        // Given - Circuit breaker is open
        CallNotPermittedException circuitOpenException =
                CallNotPermittedException.createCallNotPermittedException(CircuitBreaker.ofDefaults("productProvider"));

        when(productProvider.findSimilarIds("100"))
                .thenThrow(circuitOpenException);

        // When & Then - Should throw ProductServiceUnavailableException
        assertThatThrownBy(() -> service.handle("100"))
                .isInstanceOf(ProductServiceUnavailableException.class)
                .hasMessageContaining("temporarily unavailable");
    }

    @Test
    void shouldHandleTimeout() {
        // Given - Timeout occurs
        TimeoutException timeoutException = new TimeoutException("Request timeout");

        when(productProvider.findSimilarIds("100"))
                .thenThrow(timeoutException);

        // When & Then - Should throw ProductServiceUnavailableException
        assertThatThrownBy(() -> service.handle("100"))
                .isInstanceOf(ProductServiceUnavailableException.class)
                .hasMessageContaining("not responding");
    }

    private ProductDetail createProduct(String id, String name, double price) {
        ProductDetail product = new ProductDetail();
        product.setId(id);
        product.setName(name);
        product.setPrice(BigDecimal.valueOf(price));
        product.setAvailability(true);
        return product;
    }
}
