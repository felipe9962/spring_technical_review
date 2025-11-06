package com.felipe.spring_technical_review.application.port.out;

import com.felipe.api.model.ProductDetail;
import reactor.core.publisher.Mono;

import java.util.List;

public interface ProductProviderPort {

    /**
     * Get list of similar product IDs for a given product.
     * @param productId the product ID
     * @return list of similar product IDs, ordered by similarity
     */
    List<String> findSimilarIds(String productId);

    /**
     * Get product detail asynchronously.
     * @param productId the product ID
     * @return Mono containing the product detail
     */
    Mono<ProductDetail> getProductAsync(String productId);

}
