package com.felipe.spring_technical_review.application.service;

import com.felipe.api.model.ProductDetail;
import com.felipe.spring_technical_review.application.port.in.GetSimilarProductsService;
import com.felipe.spring_technical_review.application.port.out.ProductProviderPort;
import com.felipe.spring_technical_review.domain.exception.ProductServiceUnavailableException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.concurrent.TimeoutException;

@Service
public class GetSimilarProductsServiceServiceImpl implements GetSimilarProductsService {

    private static final Logger log = LoggerFactory.getLogger(GetSimilarProductsServiceServiceImpl.class);

    private final ProductProviderPort provider;

    public GetSimilarProductsServiceServiceImpl(ProductProviderPort provider) {
        this.provider = provider;
    }

    @Override
    @CircuitBreaker(name = "productProvider", fallbackMethod = "fallbackHandle")
    @Retry(name = "productProvider")
    public List<ProductDetail> handle(String productId) {
        log.info("Fetching similar products for productId: {}", productId);

        List<String> ids = provider.findSimilarIds(productId);

        if (ids.isEmpty()) {
            log.info("No similar products found for productId: {}", productId);
            return List.of();
        }

        log.debug("Found {} similar product IDs for productId: {}", ids.size(), productId);

        List<ProductDetail> products = Flux.fromIterable(ids)
                .flatMap(provider::getProductAsync, 10)
                .collectList()
                .block();

        log.info("Successfully retrieved {} similar products for productId: {}",
                products != null ? products.size() : 0, productId);
        return products;
    }

    /**
     * Fallback method handles different failure scenarios appropriately.
     *
     * @param productId the product ID being queried
     * @param ex the exception that triggered the fallback
     * @return empty list for 404, throws exception for service issues
     */
    private List<ProductDetail> fallbackHandle(String productId, Exception ex) {
        log.warn("Fallback triggered for productId: {}. Exception type: {}",
                productId, ex.getClass().getSimpleName());

        // Product not found (404) - acceptable, return empty
        if (ex instanceof WebClientResponseException.NotFound) {
            log.info("Product {} not found, returning empty list", productId);
            return List.of();
        }

        // Circuit breaker is open - service degraded
        if (ex instanceof CallNotPermittedException) {
            log.error("Circuit breaker is OPEN for productId: {}. Service is degraded!", productId);
            throw new ProductServiceUnavailableException(
                    "Product service is temporarily unavailable. Please try again later.", ex);
        }

        // Timeout - service is slow/unresponsive
        if (ex instanceof TimeoutException ||
                ex.getCause() instanceof TimeoutException ||
                ex.getMessage() != null && ex.getMessage().contains("timeout")) {

            log.error("Timeout while fetching similar products for productId: {}", productId);
            throw new ProductServiceUnavailableException(
                    "Product service is not responding. Please try again later.", ex);
        }

        // Case 4: Other errors - log and throw
        log.error("Unexpected error fetching similar products for productId: {}", productId, ex);
        throw new ProductServiceUnavailableException(
                "Unable to fetch similar products due to an unexpected error", ex);
    }
}
