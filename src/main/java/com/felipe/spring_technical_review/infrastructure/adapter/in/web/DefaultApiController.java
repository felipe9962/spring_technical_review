package com.felipe.spring_technical_review.infrastructure.adapter.in.web;

import com.felipe.api.DefaultApi;
import com.felipe.api.model.ProductDetail;
import com.felipe.spring_technical_review.application.port.in.GetSimilarProductsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * REST API adapter (input adapter in hexagonal architecture).
 * Implements the OpenAPI-generated interface to expose the similar products endpoint.
 * Delegates business logic to the use case and handles HTTP concerns.
 */
@RestController
public class DefaultApiController implements DefaultApi {
    private static final Logger log = LoggerFactory.getLogger(DefaultApiController.class);

    private final GetSimilarProductsService useCase;

    public DefaultApiController(GetSimilarProductsService useCase) {
        this.useCase = useCase;
    }

    @Override
    public ResponseEntity<Set<ProductDetail>> getProductSimilar(String productId) {
        log.info("Received request for similar products. ProductId: {}", productId);
        // LinkedHashSet preserves insertion order while satisfying Set contract from generated API
        Set<ProductDetail> result = new LinkedHashSet<>(useCase.handle(productId));

        log.info("Returning {} similar products for productId: {}", result.size(), productId);
        return ResponseEntity.ok(result);
    }
}
