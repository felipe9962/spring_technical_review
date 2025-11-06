package com.felipe.spring_technical_review.application.port.in;

import com.felipe.api.model.ProductDetail;
import com.felipe.spring_technical_review.domain.exception.ProductServiceUnavailableException;

import java.util.List;

/**
 * Use case for retrieving similar products based on a product ID.
 * This is the input port in hexagonal architecture.
 *
 * @throws ProductServiceUnavailableException if external service is unavailable
 */
public interface GetSimilarProductsService {
    /**
     * Retrieves product details for all products similar to the given product.
     *
     * @param productId the product identifier
     * @return list of similar products ordered by similarity, empty if none found
     */
    List<ProductDetail> handle(String productId);
}
