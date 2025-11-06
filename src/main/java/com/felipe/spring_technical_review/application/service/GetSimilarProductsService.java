package com.felipe.spring_technical_review.application.service;

import com.felipe.api.model.ProductDetail;
import com.felipe.spring_technical_review.application.port.out.ProductProviderPort;
import com.felipe.spring_technical_review.infrastructure.adapter.out.http.MockProductProvider;
import com.felipe.spring_technical_review.application.port.in.GetSimilarProductsUseCase;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;

@Service
public class GetSimilarProductsService implements GetSimilarProductsUseCase {

    private final ProductProviderPort provider;

    public GetSimilarProductsService(ProductProviderPort provider) {
        this.provider = provider;
    }

    @Override
    @CircuitBreaker(name = "productProvider", fallbackMethod = "fallbackHandle")
    @Retry(name = "productProvider")
    public List<ProductDetail> handle(String productId) {
        // Get similar IDs (blocking - single call)
        List<String> ids = provider.findSimilarIds(productId);

        // Fetch ALL product details in parallel
        return Flux.fromIterable(ids)
                .flatMap(provider::getProductAsync, 10)
                .collectList()
                .block();
    }

    // Fallback method if circuit is open or all retries fail
    private List<ProductDetail> fallbackHandle(String productId, Exception ex) {
        // Log error and return empty list or throw custom exception
        return List.of();  // Or throw new ProductNotFoundException(productId);
    }
}
