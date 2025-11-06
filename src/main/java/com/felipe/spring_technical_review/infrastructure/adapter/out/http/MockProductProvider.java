package com.felipe.spring_technical_review.infrastructure.adapter.out.http;

import com.felipe.api.model.ProductDetail;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
public class MockProductProvider {

    private final WebClient webClient;

    public MockProductProvider(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder
                .baseUrl("http://mock-product-provider.com/api")
                .build();
    }

    public List<String> findSimilarIds(String productId) {
        String[] ids = webClient.get()
                .uri("/product/{id}/similarids", productId)
                .retrieve()
                .bodyToMono(String[].class)
                .block();

        return ids != null ? List.of(ids) : List.of();
    }

    public Mono<ProductDetail> getProduct(String productId) {
        return webClient.get()
                .uri("/product/{id}", productId)
                .retrieve()
                .bodyToMono(ProductDetail.class);
    }
}
