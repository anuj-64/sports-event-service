# Sports Event Tracking Microservice

A Java Spring Boot microservice that tracks live sports events, periodically polls an external API for score updates, and publishes them to Apache Kafka.

## Features

- **REST API** for managing event status (live / not live)
- **Scheduled polling** every 10 seconds for live events
- **Kafka integration** with retry logic for reliable message delivery
- **Mock API** for local testing without external dependencies
- **Comprehensive tests** covering all major components

## Architecture

┌─────────────┐     POST /events/status     ┌──────────────────┐
│   Client    │────────────────────────────▶│  EventController │
└─────────────┘                             └────────┬─────────┘
                                                     │
                                                     ▼
                                            ┌──────────────────┐
                                            │   EventService   │
                                            │ (In-Memory Store)│
                                            └────────┬─────────┘
                                                     │
        ┌────────────────────────────────────────────┼────────────────────────────────────────┐
        │                                            │                                        │
        ▼                                            ▼                                        ▼
┌───────────────────┐   every 10s   ┌────────────────────────┐    ┌────────────────────────────┐
│ EventPolling      │──────────────▶│   ExternalApiService   │───▶│   KafkaPublisherService    │
│ Scheduler         │               │   (REST Client)        │    │   (with retry)             │
└───────────────────┘               └────────────────────────┘    └─────────────┬──────────────┘
                                                                                │
                                                                                ▼
                                                                        ┌──────────────┐
                                                                        │    Kafka     │
                                                                        │ sports-events│
                                                                        └──────────────┘
```

## Prerequisites

- Java 17+
- Maven 3.8+
- Docker & Docker Compose (for Kafka)

## Quick Start
 
 ### Option 1: Run Everything in Docker (Recommended)
 
 ```bash
 docker-compose up --build
 ```
 The application will be available at `http://localhost:8080`.
 
 ### Option 2: Local Development
 
 #### 1. Start Infrastructure (Kafka & Zookeeper)
 
 ```bash
 docker-compose up -d zookeeper kafka
 ```
 
 #### 2. Build the Application
 
 ```bash
 ./mvnw clean package
 ```
 
 #### 3. Run the Application
 
 ```bash
 ./mvnw spring-boot:run
 ```

## API Usage

### Mark Event as Live

```bash
curl -X POST http://localhost:8080/events/status \
  -H "Content-Type: application/json" \
  -d '{"eventId": "match-123", "status": "live"}'
```

Response:
```json
{
  "eventId": "match-123",
  "status": "live",
  "message": "Event status updated successfully"
}
```

### Mark Event as Not Live

```bash
curl -X POST http://localhost:8080/events/status \
  -H "Content-Type: application/json" \
  -d '{"eventId": "match-123", "status": "not_live"}'
```

### View All Live Events

```bash
curl http://localhost:8080/events/live
```

Response:
```json
{
  "count": 2,
  "events": ["match-123", "match-456"]
}
```

## Running Tests

### All Tests
```bash
./mvnw test
```

### Specific Test Class
```bash
./mvnw test -Dtest=EventServiceTest
```

### With Coverage Report
```bash
./mvnw test jacoco:report
```

## Verify Kafka Messages

```bash
docker exec -it kafka kafka-console-consumer \
  --bootstrap-server localhost:9092 \
  --topic sports-events \
  --from-beginning
```

## Configuration

Key properties in `application.yml`:

| Property | Default | Description |
|----------|---------|-------------|
| `app.external-api.base-url` | `http://localhost:8080/mock/score` | External score API URL |
| `app.kafka.topic` | `sports-events` | Kafka topic name |
| `app.scheduler.poll-interval-ms` | `10000` | Polling interval (milliseconds) |
| `app.mock-api.enabled` | `true` | Enable built-in mock API |

## Design Decisions

1. **In-Memory Store**: Used `ConcurrentHashMap` for thread-safe event state management. For production, consider Redis or a database.

2. **Single Scheduler**: One `@Scheduled` method iterates over all live events rather than creating individual timers per event, simplifying management and resource usage.

3. **Retry Strategy**: Using Spring Retry with exponential backoff (1s → 2s → 4s) for Kafka publishing to handle transient failures.

4. **Mock API**: Built-in mock endpoint (`/mock/score`) for testing without external dependencies. Disabled in production via configuration.

5. **Validation**: Input validation using Jakarta Bean Validation to ensure request integrity.

## AI-Assisted Development

This project was developed with AI assistance. The core architectural decisions (e.g., using `ConcurrentHashMap` for thread safety, `CorrelationIdFilter` for observability, and the event-driven polling model) were designed iteratively. The AI generated the boilerplate implementation, which was then reviewed and refined to ensure:

- **Robustness**: Added specific error handling and timeouts (fixed bugs in initial AI output).
- **Correctness**: Fixed retry logic to handle asynchronous Kafka futures properly.
- **Testability**: Refactored `ExternalApiService` to use injectable `RestTemplate` for better unit testing.

| Component | Status | Verification |
|-----------|--------|--------------|
| Core Architecture | Designed w/ AI | Validated against requirements |
| Services & Logic | AI Generated | Manually reviewed and bugs fixed (e.g., timeouts) |
| Tests | AI Generated | Enhanced with Integration Tests & MockRestServiceServer |

**Verification Steps:**
1. Code review to catch common AI hallucinations (e.g., unused timeouts).
2. End-to-end integration tests with Embedded Kafka.
3. Unit tests for all service components.

## Project Structure

```
sports-event-service/
├── src/main/java/com/example/sportsevent/
│   ├── SportsEventApplication.java    # Main application
│   ├── config/
│   │   └── KafkaConfig.java           # Kafka configuration
│   ├── controller/
│   │   ├── EventController.java       # REST endpoints
│   │   └── MockApiController.java     # Mock external API
│   ├── model/
│   │   ├── EventScore.java            # API response DTO
│   │   ├── EventStatusRequest.java    # Request DTO
│   │   └── ScoreMessage.java          # Kafka message
│   ├── scheduler/
│   │   └── EventPollingScheduler.java # 10s polling job
│   └── service/
│       ├── EventService.java          # Event state management
│       ├── ExternalApiService.java    # HTTP client
│       └── KafkaPublisherService.java # Kafka producer
├── src/main/resources/
│   └── application.yml                # Configuration
├── src/test/java/...                  # Test classes
├── docker-compose.yml                 # Kafka setup
├── pom.xml                            # Maven config
└── README.md                          # This file
```

## License

MIT
