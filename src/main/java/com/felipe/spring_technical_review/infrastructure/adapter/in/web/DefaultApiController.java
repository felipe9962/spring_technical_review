package com.felipe.spring_technical_review.infrastructure.adapter.in.web;

import com.felipe.api.DefaultApi;
import com.felipe.api.model.ProductDetail;
import com.felipe.spring_technical_review.application.port.in.GetSimilarProductsUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@RestController
public class DefaultApiController implements DefaultApi {

    private final GetSimilarProductsUseCase useCase;

    public DefaultApiController(GetSimilarProductsUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public ResponseEntity<Set<ProductDetail>> getProductSimilar(String productId) {
        Set<ProductDetail> result = new LinkedHashSet<>(useCase.handle(productId));

        return ResponseEntity.ok(result);
    }
}
