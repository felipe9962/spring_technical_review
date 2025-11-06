package com.felipe.spring_technical_review.infrastructure.adapter.out.http;

import com.felipe.api.model.ProductDetail;
import com.felipe.spring_technical_review.application.port.out.ProductProviderPort;
import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class MockProductProvider implements ProductProviderPort {

    private static final Logger log = LoggerFactory.getLogger(MockProductProvider.class);

    private final WebClient webClient;

    public MockProductProvider(@Value("${external.product-service.base-url}") String baseUrl) {
        ConnectionProvider connectionProvider = ConnectionProvider.builder("product-service-pool")
                .maxConnections(500)
                .pendingAcquireMaxCount(1000)
                .pendingAcquireTimeout(Duration.ofSeconds(3))
                .maxIdleTime(Duration.ofSeconds(20))
                .maxLifeTime(Duration.ofSeconds(60))
                .evictInBackground(Duration.ofSeconds(30))
                .build();

        HttpClient httpClient = HttpClient.create(connectionProvider)
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 2000)
                .responseTimeout(Duration.ofSeconds(3))
                .doOnConnected(conn -> conn
                        .addHandlerLast(new ReadTimeoutHandler(3, TimeUnit.SECONDS))
                        .addHandlerLast(new WriteTimeoutHandler(2, TimeUnit.SECONDS))
                );

        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }

    @Override
    public List<String> findSimilarIds(String productId) {
        log.debug("Calling external API to find similar IDs for productId: {}", productId);

        String[] ids = webClient.get()
                .uri("/product/{id}/similarids", productId)
                .retrieve()
                .bodyToMono(String[].class)
                .block();

        List<String> result = ids != null ? List.of(ids) : List.of();
        log.debug("Retrieved {} similar IDs for productId: {}", result.size(), productId);

        return result;
    }

    @Override
    public Mono<ProductDetail> getProductAsync(String productId) {
        log.debug("Fetching product details for productId: {}", productId);

        return webClient.get()
                .uri("/product/{id}", productId)
                .retrieve()
                .onStatus(
                        status -> status.value() == HttpStatus.NOT_FOUND.value(),
                        response -> {
                            log.warn("Product not found: {}", productId);
                            return Mono.empty();
                        }
                )
                .bodyToMono(ProductDetail.class)
                .doOnSuccess(product -> {
                    if (product != null) {
                        log.debug("Successfully fetched product: {}", product.getId());
                    }
                })
                .onErrorResume(e -> {
                    log.error("Error fetching product {}: {}", productId, e.getMessage());
                    return Mono.empty();
                });
    }
}
