# Order Matching Engine

A core-engineering backend project implementing a production-hardened limit order matching engine — similar to the matching logic used by real stock exchanges — built with Java and Spring Boot to demonstrate concurrency-safe data structures, REST API design, persistence, and clean error handling.

## Overview

This engine accepts buy/sell limit orders for any symbol, matches them against each other using **price-time priority** (best price first, oldest order first at the same price), and persists every executed trade. It supports partial fills, order cancellation with ownership checks, market depth views, and concurrent order submission across multiple symbols — all backed by per-symbol locking verified under real concurrent load testing.

## Features

- Limit order submission with automatic matching against the opposite side of the book
- Price-time priority matching (best price wins; ties broken by order arrival time)
- Partial fill support — orders can be matched across multiple counter-orders
- Order cancellation with ownership verification (403 vs 404 distinction)
- Thread-safe order books — one lock per symbol, verified with a concurrent stress test (50 threads, zero lost/duplicated trades)
- Market depth endpoint — aggregated quantity at every price level, both sides
- REST API with global exception handling and clean, consistent JSON error responses
- Trade history persisted to an embedded H2 database (survives app restarts)
- Audit logging for every order submission, trade execution, and cancellation attempt
- Interactive API documentation via Swagger UI
- Containerized with Docker
- Input validation on all incoming requests
- Unit, service-layer, controller integration, and concurrency test coverage

## Tech Stack

Java 21 · Spring Boot 4.0 (Web, Data JPA, Validation) · H2 Database · Maven · JUnit 5 · Mockito · Lombok · Docker · springdoc-openapi

## Architecture

```
model/          → Order, OrderSide, Trade, OrderBook, PriceLevel, CancelResult (core matching logic + in-memory data structures)
dto/            → OrderRequest (API request contract)
service/        → OrderBookService (manages one OrderBook per symbol, thread-safe via ConcurrentHashMap)
controller/     → OrderController (REST endpoints)
entity/         → TradeEntity (JPA persistence model for trade history)
repository/     → TradeRepository (Spring Data JPA repository)
exception/      → GlobalExceptionHandler (consistent JSON error responses)
```

Each symbol gets its own `OrderBook`, backed by two `TreeMap`s (buy side sorted highest-price-first, sell side sorted lowest-price-first), with a `Queue` at each price level enforcing time priority. A `ReentrantLock` per `OrderBook` protects every read and write, verified under concurrent load.

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/orders` | Submit a new order (matches immediately if possible, rests on book otherwise) |
| DELETE | `/api/orders/{symbol}/{orderId}?ownerId={ownerId}` | Cancel a resting order (owner-checked) |
| GET | `/api/orders/{symbol}/book` | Get the current best bid/ask for a symbol |
| GET | `/api/orders/{symbol}/depth` | Get aggregated market depth (quantity per price level) |
| GET | `/api/orders/{symbol}/trades` | Get trade history for a symbol |

Full interactive docs available at `/swagger-ui.html` once running.

### Example: Submit an order
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"symbol":"TATA","side":"BUY","price":101.50,"quantity":20,"ownerId":"trader-1"}'
```

## Running Locally

```bash
./mvnw clean install
./mvnw spring-boot:run
```

## Running with Docker

```bash
docker build -t order-matching-engine .
docker run -p 8080:8080 order-matching-engine
```

## Running Tests

```bash
./mvnw test
```
Includes unit tests (matching logic), service-layer tests (symbol isolation), controller integration tests (HTTP layer via MockMvc), and a concurrency stress test (50 threads, verifying zero lost/duplicated trades).

## Future Improvements

- Market orders and IOC/FOK order types
- WebSocket-based real-time order book updates
- Distributed deployment across multiple matching engine instances