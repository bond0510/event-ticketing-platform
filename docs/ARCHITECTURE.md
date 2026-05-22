# Event Ticketing Platform — Architecture Overview

## 1. High-Level Component Architecture

```
┌───────────────────────────────────────────────────────────────────┐
│                        API Gateway / LB                          │
│                  (Rate limiting, Auth, TLS)                      │
└────────────────────────────┬──────────────────────────────────────┘
                             │
         ┌───────────────────┼───────────────────┐
         │                   │                   │
         ▼                   ▼                   ▼
┌─────────────────┐ ┌─────────────────┐ ┌─────────────────┐
│  Event Catalog  │ │  Booking Engine │ │  Seat Management│
│    Service      │ │    Service      │ │    Service      │
│                 │ │                 │ │                 │
│ • Browse events │ │ • Create booking│ │ • Seat layout   │
│ • Search/filter │ │ • Cancel booking│ │ • Seat hold     │
│ • Event CRUD    │ │ • Apply offers  │ │ • Hold expiry   │
│   (organizer)   │ │ • View bookings │ │ • Status mgmt   │
└────────┬────────┘ └────────┬────────┘ └────────┬────────┘
         │                   │                   │
         └───────────────────┼───────────────────┘
                             │
                             ▼
               ┌──────────────────────────┐
               │     Promotions Engine    │
               │                          │
               │ • Active offers          │
               │ • Discount calculation   │
               │ • Coupon validation      │
               └────────────┬─────────────┘
                             │
                             ▼
               ┌──────────────────────────┐
               │       Data Layer         │
               │   (JPA / H2 / RDBMS)    │
               │                          │
               │ Events, Venues, Seats,   │
               │ Bookings, Users, Offers  │
               └──────────────────────────┘
```

## 2. Component Descriptions

| Component              | Responsibility                                                                    |
|------------------------|-----------------------------------------------------------------------------------|
| **API Gateway / LB**   | TLS termination, rate limiting, authentication, load balancing                     |
| **Event Catalog**      | CRUD for events and venues; browse/search by city, date, category                 |
| **Booking Engine**     | Orchestrates booking: validates seats, applies offers, creates booking records     |
| **Seat Management**    | Seat layout, availability, hold/release with TTL, optimistic locking for safety   |
| **Promotions Engine**  | Manages offers/coupons, validates validity windows, calculates discounts           |
| **Data Layer**         | Relational persistence with JPA; H2 for dev, PostgreSQL/MySQL for production      |

## 3. Conceptual Data Model

```
┌──────────┐       ┌──────────┐       ┌──────────┐
│   User   │       │  Venue   │       │  Offer   │
│──────────│       │──────────│       │──────────│
│ id       │       │ id       │       │ id       │
│ name     │       │ name     │       │ code     │
│ email    │       │ city     │       │ discount%│
│ phone    │       │ address  │       │ validFrom│
│ organizer│       │ capacity │       │ validTo  │
└──────────┘       └──────────┘       │ active   │
     │ 1               │ 1            │ eventId  │
     │                 │              └──────────┘
     │ organizes       │ hosts             │ n
     │ n               │ n                 │
     ▼                 ▼                   │
┌──────────────────────────────────────────┤
│                Event                     │
│──────────────────────────────────────────│
│ id, name, description, category          │
│ eventDate, status                        │
│ venueId (FK), organizerId (FK)           │
└──────────────────┬───────────────────────┘
                   │ 1
                   │ has
                   │ n
                   ▼
              ┌──────────┐
              │   Seat   │
              │──────────│
              │ id       │
              │ row      │
              │ number   │
              │ category │
              │ price    │
              │ status   │──────────┐
              │ eventId  │          │
              │ version  │     ┌────┴─────┐
              └──────────┘     │ SeatHold │
                   │           │──────────│
                   │ n:m       │ id       │
                   │           │ seatId   │
              ┌────┴─────┐    │ userId   │
              │ Booking  │    │ startTime│
              │──────────│    │ expiry   │
              │ id       │    │ active   │
              │ userId   │    └──────────┘
              │ eventId  │
              │ seats[]  │
              │ total    │
              │ discount │
              │ offerCode│
              │ status   │
              │ time     │
              └──────────┘
```

### Key Entities (7)

| Entity       | Purpose                                                        |
|-------------|----------------------------------------------------------------|
| **User**    | Both customers and organizers (distinguished by `organizer` flag) |
| **Venue**   | Physical location with city and capacity                       |
| **Event**   | An event at a venue with date, category, and status            |
| **Seat**    | Individual seat tied to an event with pricing tier and status  |
| **SeatHold**| Temporary reservation with TTL (10 min default)                |
| **Booking** | Confirmed ticket purchase linking user, event, and seats       |
| **Offer**   | Promotional discount code with validity window                 |

## 4. Chosen Scenario: Book Tickets with Seat Selection

### End-to-End Flow

```
Customer                    Platform                         Database
   │                           │                                │
   │  GET /api/events?city=Mumbai                               │
   │──────────────────────────▶│  Query published events        │
   │                           │───────────────────────────────▶│
   │  ◀──────────────────────── │  Return event list             │
   │                           │                                │
   │  GET /api/events/1/seats  │                                │
   │──────────────────────────▶│  Query seats for event         │
   │                           │───────────────────────────────▶│
   │  ◀──────────────────────── │  Return seat layout + pricing  │
   │                           │                                │
   │  POST /api/seats/hold     │                                │
   │  {userId, eventId, seats} │                                │
   │──────────────────────────▶│  1. Validate seats AVAILABLE   │
   │                           │  2. Set status → HELD          │
   │                           │  3. Create SeatHold (10min TTL)│
   │                           │───────────────────────────────▶│
   │  ◀──────────────────────── │  Return hold confirmations     │
   │                           │                                │
   │  POST /api/bookings       │                                │
   │  {userId, eventId, seats, │                                │
   │   offerCode}              │                                │
   │──────────────────────────▶│  1. Validate user + event      │
   │                           │  2. Verify seats held by user  │
   │                           │  3. Calculate total            │
   │                           │  4. Apply offer discount       │
   │                           │  5. Set seats → BOOKED         │
   │                           │  6. Deactivate holds           │
   │                           │  7. Create Booking (CONFIRMED) │
   │                           │───────────────────────────────▶│
   │  ◀──────────────────────── │  Return booking confirmation   │
   │                           │                                │
   │  GET /api/bookings/1      │                                │
   │──────────────────────────▶│  Fetch booking details         │
   │  ◀──────────────────────── │  Return booking + seat labels  │
```

## 5. Representative APIs

| Method | Endpoint                     | Description                              |
|--------|------------------------------|------------------------------------------|
| GET    | `/api/events?city=X&category=Y` | Browse published events by city/category |
| GET    | `/api/events/{id}`           | Get single event details                 |
| GET    | `/api/events/{id}/seats`     | View seat layout and pricing tiers       |
| GET    | `/api/events/{id}/offers`    | View active promotions for an event      |
| POST   | `/api/seats/hold`            | Hold selected seats (10-min TTL)         |
| POST   | `/api/bookings`              | Book tickets with optional offer code    |
| GET    | `/api/bookings/{id}`         | View booking confirmation                |
| POST   | `/api/bookings/{id}/cancel`  | Cancel a booking and release seats       |
| GET    | `/api/bookings?userId=X`     | List bookings for a user                 |

## 6. Double-Booking Prevention

1. **Optimistic Locking**: `@Version` on `Seat` entity prevents concurrent updates
2. **Seat Hold with TTL**: 10-minute temporary hold via `SeatHold` entity
3. **Status Machine**: Seat transitions: `AVAILABLE → HELD → BOOKED` (or back to `AVAILABLE` on expiry/cancel)
4. **Scheduled Cleanup**: `@Scheduled` job runs every 60s to release expired holds
5. **Transactional Operations**: `@Transactional` on booking and hold operations ensures atomicity
