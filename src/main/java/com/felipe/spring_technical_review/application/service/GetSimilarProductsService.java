package com.felipe.spring_technical_review.application.service;

import com.felipe.api.model.ProductDetail;
import com.felipe.spring_technical_review.infrastructure.adapter.out.http.MockProductProvider;
import com.felipe.spring_technical_review.application.port.in.GetSimilarProductsUseCase;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;

@Service
public class GetSimilarProductsService implements GetSimilarProductsUseCase {

    private final MockProductProvider provider;

    public GetSimilarProductsService(MockProductProvider provider) {
        this.provider = provider;
    }

    @Override
    public List<ProductDetail> handle(String productId) {
        // Get similar IDs (blocking - single call)
        List<String> ids = provider.findSimilarIds(productId);

        // Fetch ALL product details in parallel
        return Flux.fromIterable(ids)
                .flatMap(provider::getProduct, 10)
                .collectList()
                .block();
    }
}
