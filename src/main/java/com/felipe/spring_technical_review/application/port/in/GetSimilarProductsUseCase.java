package com.felipe.spring_technical_review.application.port.in;

import com.felipe.api.model.ProductDetail;

import java.util.List;

public interface GetSimilarProductsUseCase {
    List<ProductDetail> handle(String productId);
}
