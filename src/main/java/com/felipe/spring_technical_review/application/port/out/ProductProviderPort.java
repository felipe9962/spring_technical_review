package com.felipe.spring_technical_review.application.port.out;

import com.felipe.api.model.ProductDetail;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Output port for external product data providers.
 * This interface abstracts the external product service API.
 */
public interface ProductProviderPort {

    /**
     * Fetches similar product IDs from external service.
     * Blocking operation that may throw WebClientException.
     *
     * @param productId the product ID to find similar products for
     * @return list of similar product IDs, ordered by similarity; empty if none found
     */
    List<String> findSimilarIds(String productId);

    /**
     * Fetches product details asynchronously for parallel processing.
     * Returns empty Mono instead of error for 404/500 responses.
     *
     * @param productId the product ID to fetch
     * @return Mono containing product details, or empty Mono if not found or error
     */
    Mono<ProductDetail> getProductAsync(String productId);

}
