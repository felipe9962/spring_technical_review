package com.felipe.spring_technical_review.infrastructure.health;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;

@Component
public class ProductServiceHealthIndicator implements HealthIndicator {

    private static final Logger log = LoggerFactory.getLogger(ProductServiceHealthIndicator.class);

    private final WebClient webClient;
    private final String baseUrl;

    public ProductServiceHealthIndicator(
            WebClient productServiceWebClient,
            @Value("${external.product-service.base-url}") String baseUrl) {
        this.webClient = productServiceWebClient;
        this.baseUrl = baseUrl;
    }

    @Override
    public Health health() {
        try {
            // Try to hit a lightweight endpoint (similarids is cheap)
            webClient.get()
                    .uri("/product/1/similarids")
                    .retrieve()
                    .bodyToMono(String[].class)
                    .timeout(Duration.ofSeconds(2))
                    .block();

            return Health.up()
                    .withDetail("service", "Product Service")
                    .withDetail("url", baseUrl)
                    .build();

        } catch (Exception e) {
            log.warn("Product service health check failed: {}", e.getMessage());
            return Health.down()
                    .withDetail("service", "Product Service")
                    .withDetail("url", baseUrl)
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
}