# Stayline

Two guests, one room, same night. Stayline makes sure only one of them gets it, however many requests hit the API at once.

Java 21, Spring Boot 4, PostgreSQL 18, Redis, k6.

## The problem

The obvious way to book a room is to check, then insert:

```
SELECT ... FROM booking WHERE room_id = ? AND check_in < ? AND check_out > ?   -- nothing found
INSERT INTO booking ...
```

That works when requests take turns. Under load they don't. Two requests run the `SELECT` before either `INSERT` commits. Both see an empty room. Both book it.

```mermaid
sequenceDiagram
    participant A as Request A
    participant DB as PostgreSQL
    participant B as Request B
    A->>DB: any overlap for room 101?
    B->>DB: any overlap for room 101?
    DB-->>A: no
    DB-->>B: no
    A->>DB: INSERT booking
    B->>DB: INSERT booking
    Note over DB: room 101 is now booked twice
```

`@Transactional` won't save you here. Under PostgreSQL's default `READ COMMITTED` isolation, neither transaction can see the other's uncommitted row.

## Results

The test: 100 virtual users try to book the same 50 rooms, for the same dates, at the same moment. That's 5,000 requests, and exactly 50 should succeed. Each setup ran 3 times.

Medians:

| | Without lock | With lock |
|---|---|---|
| Double bookings (overlapping pairs) | 147 | **0** |
| Successful bookings (expected 50) | 114 | **50** |
| Rooms booked more than once | 33 / 50 | **0 / 50** |
| Server errors (`5xx`) | 0 | 0 |
| p95 latency | 30.3 ms | 31.4 ms |
| Requests per second | 1,369 | 1,462 |

<details>
<summary>All runs</summary>

| Setup | Run | Double bookings | Successful | p50 ms | p95 ms | p99 ms | Requests/s |
|---|---|---|---|---|---|---|---|
| Without lock | 1 | 279 | 155 | 14.0 | 42.9 | 70.4 | 1,369 |
| Without lock | 2 | 147 | 110 | 11.5 | 30.3 | 45.7 | 1,435 |
| Without lock | 3 | 141 | 114 | 11.2 | 30.1 | 42.5 | 1,296 |
| With lock | 1 | 0 | 50 | 15.0 | 56.2 | 84.6 | 1,324 |
| With lock | 2 | 0 | 50 | 12.8 | 31.4 | 43.1 | 1,466 |
| With lock | 3 | 0 | 50 | 13.8 | 28.7 | 41.0 | 1,463 |

</details>

Without the lock, 114 bookings went through for 50 rooms. With it, exactly 50.

A successful request creates a hold (see [Holds](#holds)). Holds and confirmed bookings block a room the same way, so the counts cover both.

The lock costs nothing you can measure here. The gap between the two columns is smaller than the gap between runs. Each locked transaction is short, and a request for room 12 never waits on room 40.

In the unlocked runs, no room got more than 10 bookings. 10 is the HikariCP pool size: only 10 requests can sit between the check and the insert at once.

Test script: [`load-tests/double-booking.js`](load-tests/double-booking.js). Double-booking count: [`load-tests/double-bookings.sql`](load-tests/double-bookings.sql).

## The fix: two layers

**1. Lock the room row.** Before checking for overlaps, the booking transaction locks the room:

```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
Optional<Room> findForUpdateById(UUID id);
```

That's a `SELECT ... FOR UPDATE`. Requests for the same room now take turns, so the overlap check always sees the latest committed booking. Requests for different rooms still run in parallel.

**2. Let PostgreSQL refuse overlaps.** An exclusion constraint rejects any two confirmed bookings for one room with overlapping dates:

```sql
ALTER TABLE booking ADD CONSTRAINT booking_no_overlap
    EXCLUDE USING gist (room_id WITH =, daterange(check_in, check_out, '[)') WITH &&)
    WHERE (status = 'CONFIRMED');
```

A stay is a half-open range `[checkIn, checkOut)`, so a new guest can arrive the day the last one leaves. Cancelled bookings don't block anything. When the constraint rejects an insert (SQLState `23P01`), the API answers `409 ROOM_UNAVAILABLE`, the same as the normal overlap check.

**Why both?** The lock keeps requests in line. The constraint keeps the data honest.

The constraint is the real guarantee. A bug, a manual `INSERT` or a second service still can't create an overlap. On its own, though, it breaks under load. A run with the constraint and no row lock had 0 double bookings, but 99 of 5,000 requests failed with `500`. Concurrent inserts deadlocked inside PostgreSQL, and the stuck transactions held every pooled connection until requests timed out (p99: 30 seconds). With the row lock, requests for a room queue up before they reach the insert, so there's nothing to deadlock on.

## Holds

Real checkouts reserve first and pay later. `POST /bookings` creates a booking in status `HELD` with an `expiresAt`, 10 minutes ahead by default. An admin turns it into `CONFIRMED` with `POST /bookings/{id}/confirm`, for example once the payment arrives. If nobody confirms in time, the hold becomes `EXPIRED` and the dates are free again.

A hold is a row in `booking`, not a key in Redis. The exclusion constraint covers `HELD` and `CONFIRMED`, so the guarantee above holds for both.

Expiry runs on two paths:

- **In the booking transaction.** Under the room lock, the transaction first marks the room's holds past `expires_at` as `EXPIRED`, then checks for overlaps. An expired hold never blocks a guest, even with Redis down.
- **In Redis.** Each hold id goes into a sorted set, scored by its expiry time. A job reads the due ids every 5 seconds and expires them in PostgreSQL, so statuses and availability stay current. `ZREM` gives each id to one app instance only.

Confirm and expiry are both conditional `UPDATE`s on the row (`WHERE status = 'HELD' AND expires_at > now()`, and the reverse). PostgreSQL runs them one after the other, so exactly one wins. Every expiry decision uses the database clock.

Why not Redis keyspace notifications, which fire when a key's TTL runs out? Redis sends each one once and doesn't store it. If the app is down at that moment, the event is lost.

## Alternatives considered

- **`SERIALIZABLE` isolation.** Stops the race, but PostgreSQL aborts the losers with serialization failures, and every caller needs a retry loop.
- **Optimistic locking (`@Version` on the room).** Fine when contention is low. With 100 users on one room, almost every request loses the version check and retries.
- **`synchronized` or any in-memory lock.** Works until you start a second instance.

## Run it

Requirements: Java 21 and Docker.

```bash
docker compose up -d stayline-db stayline-redis

STAYLINE_JWT_SECRET=$(openssl rand -hex 32) \
STAYLINE_ADMIN_EMAIL=admin@stayline.test \
STAYLINE_ADMIN_PASSWORD=change-me-please \
./gradlew bootRun
```

- `STAYLINE_JWT_SECRET` is required, at least 32 characters.
- `STAYLINE_HOLD_TTL` is optional, default `10m`.
- The admin variables are optional. When set, the app creates that admin user at startup if it does not exist.
- Flyway creates the schema and seeds 3 hotels with 20 rooms each.

## Reproduce the load test

With the app running on `localhost:8080`:

```bash
./load-tests/run.sh
```

The script wipes all bookings and old load-test users, runs k6 in Docker (`grafana/k6:2.4.0`), then prints response counts, latency and the double-booking count from the database. Change the load with `VUS` and `ROOMS`, for example `VUS=200 ROOMS=60 ./load-tests/run.sh`. The seed data has 60 rooms.

It tests the code as it is, so it reproduces the "with lock" column. The "without lock" numbers come from the same script and parameters, run against the same flow with the row lock and the constraint removed.

## API

Every response uses one envelope: `{ "success": true, "data": ..., "page": ... }` or `{ "success": false, "error": { "code", "message", "details" } }`. List endpoints take `page`, `size` (max 100) and `sort`.

| Method | Path | Access |
|---|---|---|
| `POST` | `/auth/register` | public |
| `POST` | `/auth/login` | public, returns a JWT |
| `GET` | `/users/me` | signed in |
| `GET` | `/users` | admin |
| `GET` | `/hotels?city=` | public |
| `GET` | `/hotels/{id}/rooms?type=` | public, `type` is `double-room`, `sea-view` or `suite` |
| `GET` | `/rooms/{id}/availability?from=&to=` | public |
| `POST` | `/bookings` | signed in, creates a hold |
| `POST` | `/bookings/{id}/confirm` | admin |
| `GET` | `/bookings?roomId=&status=&userId=` | signed in. Guests see only their own bookings |
| `GET` | `/bookings/{id}` | owner or admin |
| `DELETE` | `/bookings/{id}` | owner or admin, cancels the booking |
| `POST` | `/bookings/{id}/fees` | admin, confirmed bookings only |

## Test environment

- Apple M5, 10 CPU cores, 16 GB RAM.
- Docker: 10 CPUs, 8 GB memory.
- App on the host through `./gradlew bootRun`, default HikariCP pool (10 connections) and Tomcat threads.
- PostgreSQL 18 (`postgres:18-alpine`) and k6 2.4.0, both in Docker.
- k6: `VUS=100`, `ROOMS=50`, executor `per-vu-iterations`. Each virtual user books every room once, for the same 3-night stay 30 days ahead. Login happens in `setup()` and is not measured.
