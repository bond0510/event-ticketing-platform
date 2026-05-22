# Event Ticketing Platform

An online B2C event ticketing platform built with **Java 17** and **Spring Boot 3.2**, supporting seat-based reservations, promotional pricing, and double-booking prevention.

## Chosen Scenario

**Book tickets with seat selection** — end-to-end flow covering:
1. Browse events by city/category
2. View seat layout and pricing tiers
3. Hold seats (10-minute TTL)
4. Book tickets with optional promo code
5. View/cancel bookings

## Quick Start

```bash
# Build and run tests
mvn clean test

# Run the application
mvn spring-boot:run

# The API is available at http://localhost:8080
# H2 Console at http://localhost:8080/h2-console (JDBC URL: jdbc:h2:mem:ticketingdb)
```

## API Endpoints

| Method | Endpoint                         | Description                          |
|--------|----------------------------------|--------------------------------------|
| GET    | `/api/events?city=Mumbai`        | Browse events by city                |
| GET    | `/api/events/{id}`               | Get event details                    |
| GET    | `/api/events/{id}/seats`         | View seat layout & pricing           |
| GET    | `/api/events/{id}/offers`        | View active promotions               |
| POST   | `/api/seats/hold`                | Hold seats (10-min expiry)           |
| POST   | `/api/bookings`                  | Book tickets                         |
| GET    | `/api/bookings/{id}`             | View booking                         |
| POST   | `/api/bookings/{id}/cancel`      | Cancel booking                       |
| GET    | `/api/bookings?userId={id}`      | List user's bookings                 |

## Sample API Calls

```bash
# Browse events in Mumbai
curl http://localhost:8080/api/events?city=Mumbai

# View seats for event 1
curl http://localhost:8080/api/events/1/seats

# Hold seats
curl -X POST http://localhost:8080/api/seats/hold \
  -H "Content-Type: application/json" \
  -d '{"userId": 2, "eventId": 1, "seatIds": [1, 2]}'

# Book tickets with promo code
curl -X POST http://localhost:8080/api/bookings \
  -H "Content-Type: application/json" \
  -d '{"userId": 2, "eventId": 1, "seatIds": [1, 2], "offerCode": "EARLY20"}'

# View booking
curl http://localhost:8080/api/bookings/1
```

## Test Coverage

**98% instruction coverage** via JaCoCo with 98 tests across:
- Service layer unit tests (Mockito)
- Controller tests (MockMvc + WebMvcTest)
- Full integration tests (SpringBootTest)
- Model, DTO, and exception tests

```bash
# Run tests with coverage report
mvn clean test

# View report at: target/site/jacoco/index.html
```

## Documentation

- [Architecture Overview](docs/ARCHITECTURE.md) — component diagram, data model, scenario flow, API list
- [Architecture Decisions](docs/ARCHITECTURE_DECISIONS.md) — tech choices, trade-offs, assumptions, scaling path

## Tech Stack

- Java 17, Spring Boot 3.2.5, Spring Data JPA, H2 Database
- JUnit 5, Mockito, MockMvc, JaCoCo
