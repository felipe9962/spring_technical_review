package com.felipe.spring_technical_review.infrastructure.adapter.out.http;

import com.felipe.api.model.ProductDetail;
import com.felipe.spring_technical_review.application.port.out.ProductProviderPort;
import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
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

    private final WebClient webClient;

    public MockProductProvider() {
        // 1. Connection pooling configuration
        ConnectionProvider connectionProvider = ConnectionProvider.builder("custom")
                .maxConnections(100)           // Max 100 connections
                .pendingAcquireMaxCount(200)   // Max 200 waiting requests
                .pendingAcquireTimeout(Duration.ofSeconds(5))
                .build();

        // 2. HTTP client with timeouts
        HttpClient httpClient = HttpClient.create(connectionProvider)
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 2000)  // 2s connect timeout
                .responseTimeout(Duration.ofSeconds(3))               // 3s response timeout
                .doOnConnected(conn -> conn
                        .addHandlerLast(new ReadTimeoutHandler(3, TimeUnit.SECONDS))   // 3s read
                        .addHandlerLast(new WriteTimeoutHandler(2, TimeUnit.SECONDS))  // 2s write
                );

        // 3. WebClient with configured HTTP client
        this.webClient = WebClient.builder()
                .baseUrl("http://localhost:3001")
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }

    @Override
    public List<String> findSimilarIds(String productId) {
        String[] ids = webClient.get()
                .uri("/product/{id}/similarids", productId)
                .retrieve()
                .bodyToMono(String[].class)
                .block();

        return ids != null ? List.of(ids) : List.of();
    }

    @Override
    public Mono<ProductDetail> getProductAsync(String productId) {
        return webClient.get()
                .uri("/product/{id}", productId)
                .retrieve()
                .onStatus(
                        status -> status.value() == HttpStatus.NOT_FOUND.value(),
                        response -> Mono.empty()  // Return empty if 404
                )
                .bodyToMono(ProductDetail.class)
                .onErrorResume(e -> Mono.empty());  // Handle other errors gracefully
    }
}
