
# Similar Products API - Technical Test

Spring Boot application that provides similar products information by aggregating data from existing product services.

## 🚀 Quick Start

```bash
# Build and run
mvn clean package -DskipTests
mvn spring-boot:run

# Test the API
curl http://localhost:5000/product/1/similar
```

**Swagger UI**: http://localhost:5000/swagger-ui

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
- Docker & Docker Compose (for running the complete environment)

## 🔧 Building the Application

### Local Development

```bash
# Clean and compile
mvn clean compile

# Run tests
mvn test

# Package
mvn package -DskipTests

# Run the application
mvn spring-boot:run
```

The application will start on **port 5000**.

### Docker (Optional)

```bash
# Build JAR first
mvn clean package -DskipTests

# Start with docker-compose
docker-compose up -d --build

# Or build/run manually
docker build -t similar-products-api .
docker run -p 5000:5000 similar-products-api
```

## 🧪 Testing

```bash
# Unit & integration tests
mvn test

# Manual API test
curl http://localhost:5000/product/1/similar
```

**Performance Metrics:**
- Throughput: 300+ req/s
- Avg Response: 3-50ms
- Circuit breaker opens during error scenarios (expected behavior)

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


## 👨‍💻 Author

Felipe Casanueva - Backend Java Developer

## 📄 License

This project is for technical assessment purposes.