package com.felipe.spring_technical_review.infrastructure.adapter.out.http;

import com.felipe.api.model.ProductDetail;
import com.felipe.spring_technical_review.application.port.out.ProductProviderPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
public class MockProductProvider implements ProductProviderPort {

    private static final Logger log = LoggerFactory.getLogger(MockProductProvider.class);

    private final WebClient webClient;

    public MockProductProvider(WebClient productServiceWebClient) {
        this.webClient = productServiceWebClient;
    }

    @Override
    public List<String> findSimilarIds(String productId) {
        log.debug("Calling external API to find similar IDs for productId: {}", productId);

        String[] ids = webClient.get()
                .uri("/product/{id}/similarids", productId)
                .retrieve()
                .bodyToMono(String[].class)
                .block();

        List<String> result = ids != null ? List.of(ids) : List.of();
        log.debug("Retrieved {} similar IDs for productId: {}", result.size(), productId);

        return result;
    }

    @Override
    public Mono<ProductDetail> getProductAsync(String productId) {
        log.debug("Fetching product details for productId: {}", productId);

        return webClient.get()
                .uri("/product/{id}", productId)
                .retrieve()
                .onStatus(
                        status -> status.value() == HttpStatus.NOT_FOUND.value(),
                        response -> {
                            log.warn("Product not found: {}", productId);
                            return Mono.empty();
                        }
                )
                .bodyToMono(ProductDetail.class)
                .doOnSuccess(product -> {
                    if (product != null) {
                        log.debug("Successfully fetched product: {}", product.getId());
                    }
                })
                .onErrorResume(e -> {
                    log.error("Error fetching product {}: {}", productId, e.getMessage());
                    return Mono.empty();
                });
    }
}
