
# Similar Products API - Technical Test

Spring Boot application that provides similar products information by aggregating data from existing product services.

## 🏗️ Architecture

This project follows **Hexagonal Architecture \(Ports \& Adapters\)** principles with clean separation of concerns:

- `domain/` — Domain entities and business rules
- `application/` — Business logic (core)
    - `port/in/` — Input ports (use cases)
    - `port/out/` — Output ports (external interfaces)
    - `service/` — Use case implementations
- `infrastructure/` — External concerns
    - `adapter/in/` — Input adapters (REST API)
    - `adapter/out/` — Output adapters (HTTP clients)
    - `config/` — Spring configuration

### Key Design Decisions

- **API-First Design**: OpenAPI specification drives the API contract
- **Reactive Programming**: WebClient with non-blocking I/O for high performance
- **Resilience Patterns**: Circuit breaker, retry logic, and timeouts using Resilience4j
- **Connection Pooling**: Optimized HTTP client with connection reuse
- **Parallel Processing**: Concurrent product detail fetching (up to 10 parallel requests)

## 🚀 Technologies

- **Java 17**
- **Spring Boot 3.5.7**
- **Spring WebFlux** (reactive HTTP client)
- **Resilience4j** (circuit breaker, retry, timeout)
- **OpenAPI Generator** (API-first development)
- **Project Reactor** (reactive streams)
- **Maven**

## 📋 Requirements

- Java 17+
- Maven 3.8+
- Docker (for running tests and mock services)

## 🔧 Building the Application

```bash
# Clean and compile
mvn clean compile

# Run tests
mvn test

# Package
mvn package

# Run the application
mvn spring-boot:run
```

The application will start on **port 5000**.

## 🧪 Testing

### Manual Testing

1. Start the mock services:
```bash
docker-compose up -d simulado influxdb grafana
```

2. Verify mock services are running:
```bash
curl http://localhost:3001/product/1/similarids
```

3. Test your API:
```bash
curl http://localhost:5000/product/1/similar
```

### Performance Testing

Run the k6 performance test:
```bash
docker-compose run --rm k6 run scripts/test.js
```

View results at: http://localhost:3000/d/Le2Ku9NMk/k6-performance-test

### Performance Test Results

**Expected Results:**
- **Throughput:** 300-350 requests/second
- **Average Response Time:** 3-50ms (varies based on circuit breaker state)
- **95th Percentile:** 10-30ms
- **Test Scenarios:** 5 scenarios (normal, notFound, error, slow, verySlow)

**Note on Performance Variability:**

The test includes "slow" and "verySlow" scenarios that intentionally trigger timeouts and circuit breaker activation. This is **expected behavior** that demonstrates resilience:

1. **First run (circuit closed):** ~3ms average - all requests processed normally
2. **During slow scenarios:** Circuit breaker opens due to timeouts
3. **Subsequent runs:** ~45ms average - mix of successful and fast-fail responses

The performance degradation shows that:
- ✅ Timeouts are working (3-second limit enforced)
- ✅ Circuit breaker activates correctly (fails fast when service is slow)
- ✅ Application remains stable under stress
- ✅ Fallback mechanism prevents cascading failures

**This variability is a feature, not a bug** - it demonstrates production-grade resilience patterns.

#### Interpreting Results

**✅ Good Results:**
- `http_req_duration avg`: 3-50ms
- `http_reqs`: 300+ req/s
- Tests run: 6/6 passed
- No fatal errors

**⚠️ Warning Signs:**
- `http_req_duration avg`: >100ms consistently
- Many "connection refused" errors
- Tests failing

**🔴 Problems:**
- Application crashes
- Memory leaks
- Continuous 500 errors

#### Consistent Performance Testing

For consistent benchmark results (without circuit breaker interference):

1. Test only "normal" scenario by modifying `scripts/test.js`
2. Or restart application between tests to reset circuit breaker state

## 📡 API Endpoint

### GET /product/{productId}/similar

Returns similar products for a given product ID, ordered by similarity.

**Response**: `200 OK`
```json
[
  {
    "id": "1",
    "name": "Product Name",
    "price": 99.99,
    "availability": true
  }
]
```

**Response**: `404 Not Found` - When product does not exist

**Swagger UI**: http://localhost:5000/swagger-ui

**OpenAPI Spec**: http://localhost:5000/v3/api-docs

## ⚡ Performance Features

### 1. Parallel Processing
- Fetches product details concurrently (up to 10 parallel requests)
- Uses reactive Flux with flatMap for non-blocking operations

### 2. Connection Pooling
- Reuses HTTP connections (max 100 connections)
- Reduced connection overhead

### 3. Timeouts
- Connect timeout: 2 seconds
- Response timeout: 3 seconds
- Read/Write timeouts: 3s/2s respectively

### 4. Resilience
- **Circuit Breaker**: Opens after 50% failure rate (10-request window)
- **Retry**: Retries once after 100ms on transient failures
- **Fallback**: Returns empty list when circuit is open

## 🏛️ Hexagonal Architecture Benefits

1. **Testability**: Business logic independent of infrastructure
2. **Flexibility**: Easy to swap implementations (e.g., REST → gRPC)
3. **Maintainability**: Clear separation of concerns
4. **Domain-Driven**: Core business logic isolated from technical details

## 🔌 Output Port Pattern

The application uses output ports (interfaces) to decouple from external services:

```java
// Application layer defines the contract
public interface ProductProviderPort {
    List<String> findSimilarIds(String productId);
    Mono<ProductDetail> getProductAsync(String productId);
}

// Infrastructure layer implements it
@Component
public class MockProductProvider implements ProductProviderPort {
    // HTTP client implementation
}
```

This allows easy replacement with alternative implementations (cache, database, different API).

## 📊 Resilience Configuration

Configuration can be adjusted in `application.yml`:

```yaml
resilience4j:
  circuitbreaker:
    instances:
      productProvider:
        slidingWindowSize: 10
        failureRateThreshold: 50
        waitDurationInOpenState: 10s
  retry:
    instances:
      productProvider:
        maxAttempts: 2
        waitDuration: 100ms
```

## 👨‍💻 Author

Felipe Casanueva - Backend Java Developer

## 📄 License

This project is for technical assessment purposes.