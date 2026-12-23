# Database model

Hibernate generates tables in H2 or MySQL. IDs are BIGINT identity columns. Entity classes store relationship IDs and the service validates ownership and relevant records; a production deployment should add explicit foreign key constraints and schema migrations.

| Table | Key columns | Purpose |
|---|---|---|
| accounts | id, email (unique), name, password_hash, role, active, created_at | Authentication and account roles |
| stations | id, owner_id, name, city, address, description, latitude, longitude, amenities, image, status, reservable, updated_at | Station operator's listing |
| chargers | id, station_id, label, connector, power_kw, rate, status, updated_at | Individual charging point |
| vehicles | id, user_id, name, registration, connector | Driver's EV profiles |
| bookings | id, user_id, station_id, charger_id, vehicle_id, starts_at, ends_at, status, energy_kwh, rate, amount, code (unique), created_at, reminded | Reservation and locked quote |
| payments | id, booking_id (unique), user_id, amount, reference, method, status, created_at | One simulated payment for each booking |
| reviews | id, booking_id (unique), station_id, user_id, rating, comment, created_at | One review after completion |
| notices | id, user_id, message, seen, created_at | In-app messages/reminders |
| tickets | id, user_id, subject, message, reply, status, created_at | User support tickets |

Logical relationship diagram:

```mermaid
erDiagram
  ACCOUNTS ||--o{ STATIONS : owns
  ACCOUNTS ||--o{ VEHICLES : registers
  STATIONS ||--o{ CHARGERS : contains
  ACCOUNTS ||--o{ BOOKINGS : reserves
  STATIONS ||--o{ BOOKINGS : hosts
  CHARGERS ||--o{ BOOKINGS : serves
  VEHICLES ||--o{ BOOKINGS : assigned_to
  BOOKINGS ||--o| PAYMENTS : payment
  BOOKINGS ||--o| REVIEWS : review
  ACCOUNTS ||--o{ NOTICES : receives
  ACCOUNTS ||--o{ TICKETS : submits
```

## Booking state machine

RESERVED → CONFIRMED → CHARGING → COMPLETED

Alternative terminal states: CANCELLED (user/owner cancellation), EXPIRED (unpaid hold), MISSED (confirmed booking without check-in after slot ends). A simulated paid cancellation changes payment status to DEMO_REFUNDED; there is no financial transaction.

The booking contains immutable quote fields and UTC Instants for start/end. Frontend formats them in the user's local time. Time intervals use half-open overlap logic (existing start < requested end and existing end > requested start).

