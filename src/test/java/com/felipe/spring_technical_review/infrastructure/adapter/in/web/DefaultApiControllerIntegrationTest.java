package com.felipe.spring_technical_review.infrastructure.adapter.in.web;

import com.felipe.api.model.ProductDetail;
import com.felipe.spring_technical_review.application.port.in.GetSimilarProductsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DefaultApiController.class)
class DefaultApiControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GetSimilarProductsService useCase;

    @Test
    void shouldReturnSimilarProducts() throws Exception {
        // Given
        ProductDetail product1 = createProduct("1", "Product 1", 10.0);
        ProductDetail product2 = createProduct("2", "Product 2", 20.0);
        when(useCase.handle("100")).thenReturn(List.of(product1, product2));

        // When & Then
        mockMvc.perform(get("/product/100/similar"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$[0].id").value("1"))
                .andExpect(jsonPath("$[0].name").value("Product 1"))
                .andExpect(jsonPath("$[1].id").value("2"));
    }

    @Test
    void shouldReturnEmptyArrayWhenNoSimilarProducts() throws Exception {
        // Given
        when(useCase.handle("999")).thenReturn(List.of());

        // When & Then
        mockMvc.perform(get("/product/999/similar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    private ProductDetail createProduct(String id, String name, double price) {
        ProductDetail product = new ProductDetail();
        product.setId(id);
        product.setName(name);
        product.setPrice(BigDecimal.valueOf(price));
        product.setAvailability(true);
        return product;
    }
}