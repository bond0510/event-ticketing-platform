# Architecture Decisions & Trade-offs

## 1. Technology Choices

| Decision              | Choice                  | Rationale                                              |
|-----------------------|-------------------------|--------------------------------------------------------|
| **Language**          | Java 17                 | Strong typing, mature ecosystem, enterprise support    |
| **Framework**         | Spring Boot 3.2         | Convention over config, embedded server, rich ecosystem|
| **Database (Dev)**    | H2 (in-memory)          | Zero-config, fast for dev/testing                      |
| **Database (Prod)**   | PostgreSQL (recommended)| ACID, proven at scale, row-level locking               |
| **ORM**               | Spring Data JPA         | Repository abstraction, JPQL, optimistic locking       |
| **Test Framework**    | JUnit 5 + Mockito       | Industry standard, MockMvc for controller tests        |
| **Coverage**          | JaCoCo                  | Integrated with Maven, ~98% instruction coverage       |
| **API Style**         | REST / JSON             | Ubiquitous, cacheable, client-friendly                 |

## 2. Key Architecture Decisions

### ADR-1: Monolithic Architecture (for MVP)
- **Decision**: Single Spring Boot application with layered architecture
- **Rationale**: Faster development, simpler deployment, easier debugging for an MVP
- **Trade-off**: Harder to scale individual components independently
- **Future**: Extract into microservices (Event, Booking, Seat, Offer) when traffic demands

### ADR-2: Optimistic Locking for Seat Management
- **Decision**: Use `@Version` annotation on `Seat` entity
- **Rationale**: Prevents double-booking via CAS (Compare-And-Swap) semantics
- **Trade-off**: Requires retry logic on `OptimisticLockException` in high contention
- **Alternative**: Pessimistic locking (`SELECT FOR UPDATE`) — heavier but guaranteed

### ADR-3: Seat Hold with TTL (10 minutes)
- **Decision**: Explicit `SeatHold` entity with scheduled cleanup
- **Rationale**: Prevents seat hoarding; gives users time to complete booking
- **Trade-off**: Scheduled job has up to 60s lag in releasing expired holds
- **Alternative**: Redis TTL-based holds for sub-second expiry accuracy

### ADR-4: H2 for Development, RDBMS for Production
- **Decision**: In-memory H2 with SQL initialization for dev; swap to PostgreSQL for prod
- **Rationale**: Zero setup for demos; production-ready with config change
- **Trade-off**: Some H2-specific behaviors may differ from PostgreSQL

### ADR-5: Direct Entity Serialization for Offers
- **Decision**: Serialize `Offer` entity directly with `@JsonIgnore` on back-references
- **Rationale**: Simple for read-only endpoints
- **Trade-off**: Exposes internal model structure to clients
- **Better**: Use DTOs for all public responses (done for Event, Booking, Seat)

## 3. Assumptions

1. **Authentication/Authorization** is handled externally (API Gateway / OAuth2); the current implementation trusts `userId` in requests
2. **Payment processing** is out of scope — bookings are confirmed immediately
3. **Seat layout** is flat (row + number); no complex venue maps
4. **Single event instance per date** — no recurring event series modeling
5. **Offer codes are per-event**, not platform-wide
6. **No notification system** — email/SMS confirmations would be added as a separate service
7. **Flash sale traffic** would be handled by horizontal scaling + Redis caching + message queues in production

## 4. Scaling Considerations (Production Path)

| Concern                | Strategy                                                       |
|------------------------|----------------------------------------------------------------|
| **Flash-sale spikes**  | Queue-based booking (RabbitMQ/Kafka) to serialize seat claims  |
| **Read scaling**       | Redis/Memcached cache for event catalog and seat layouts       |
| **Write scaling**      | Database sharding by event/venue; read replicas                |
| **Rate limiting**      | API Gateway with per-user rate limits                          |
| **Idempotency**        | Idempotency keys on booking requests to prevent duplicates     |
| **Monitoring**         | Spring Actuator + Prometheus + Grafana                         |

## 5. Test Coverage Summary

- **98% instruction coverage** (JaCoCo)
- **98 tests total**: Unit tests (service + controller + model + DTO + exception) + Integration tests
- **Testing layers**: Mock-based unit tests, MockMvc controller tests, full Spring Boot integration tests
