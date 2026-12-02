# UrbanGlide: Ride-Hailing Microservices Platform

A ride-hailing backend (think a small Uber/Ola) built as **8 Spring Boot microservices** using Spring Cloud. It covers service discovery, an API gateway, client-side load balancing, service-to-service calls with OpenFeign, circuit breakers, and stateless JWT security. A small **React** frontend sits on top, and the whole stack runs with one `docker compose up`.

[![Docker images](https://github.com/sufianabcy/urbanglide-microservices/actions/workflows/docker-publish.yml/badge.svg)](https://github.com/sufianabcy/urbanglide-microservices/actions/workflows/docker-publish.yml)
[![Docker Hub](https://img.shields.io/badge/Docker%20Hub-littleslup%2Furbanglide--*-2496ed?logo=docker&logoColor=white)](https://hub.docker.com/u/littleslup)
![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1-brightgreen)
![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2025.1-brightgreen)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue)
![React](https://img.shields.io/badge/React-18-61dafb)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ed)

---

## Contents

- [Architecture](#architecture)
- [Technologies and patterns](#technologies-and-patterns)
- [Services](#services)
- [Ride lifecycle](#ride-lifecycle)
- [Running it](#running-it)
- [API quick tour](#api-quick-tour)
- [Testing](#testing)
- [Project structure](#project-structure)

---

## Architecture

```mermaid
flowchart LR
    UI[React frontend<br/>nginx :3000] -->|/api/* + Bearer JWT| GW[API Gateway :9000]
    GW -->|lb://| US[UserService :9004<br/>auth + JWT + orchestration]
    GW -->|lb://| RS
    GW -->|lb://| DS
    GW -->|lb://| PS
    GW -->|lb://| LS[LocationService :9005]
    GW -->|lb://| NS

    US -->|Feign + LB| RS[RideService x2 :9003]
    US -->|Feign + LB| DS[DriverService x2 :9001]
    US -->|Feign| PS[PaymentService :9002]

    RS -->|Feign + CircuitBreaker| DS
    RS -->|Feign + CircuitBreaker| PS
    RS -->|Feign| NS[NotificationService :9006]

    EU[(Eureka :8761)] -. registry .- GW
    EU -. registry .- US
    EU -. registry .- RS
    EU -. registry .- DS
    EU -. registry .- PS

    US --- DB1[(user_db)]
    RS --- DB2[(ride_db)]
    DS --- DB3[(driver_db)]
    PS --- DB4[(payment_db)]
```

The client only talks to the **API Gateway**. The gateway asks **Eureka** where each service lives and spreads requests across the running instances. **UserService** handles login and the JWT. It also acts as the client-facing orchestrator: it reads the user id from the token and calls the internal services through **OpenFeign**.

---

## Technologies and patterns

| Area | What is used | Where / how |
|---|---|---|
| **Microservices** | Spring Boot 4.1, Java 17 | 8 independently deployable services, each with its own `pom.xml` and Dockerfile |
| **Service discovery** | Netflix Eureka (Spring Cloud) | `EurekaServer`. Every service registers itself, and callers find each other by name, not by hard-coded host or port |
| **API Gateway** | Spring Cloud Gateway (WebMVC) | `ApiGateway`. One entry point on `:9000` with path-based routes (`/users/**`, `/rides/**`, `/drivers/**`, …) |
| **Load balancing** | Spring Cloud LoadBalancer (round robin) | Gateway routes use `lb://ServiceName`, and Feign clients are load-balanced too. Docker Compose runs **2 replicas** each of RideService and DriverService to show it |
| **Service-to-service communication** | Spring Cloud OpenFeign | Declarative REST clients, for example `UserService → RideService/DriverService/PaymentService` and `RideService → DriverService/PaymentService/NotificationService` |
| **Fault tolerance** | Resilience4j circuit breaker | `@CircuitBreaker` with fallbacks on RideService's calls to DriverService and PaymentService (sliding window 5, 50% failure threshold, 10s open state). Business errors (404/409/400) are ignored so they never trip the breaker |
| **Authentication** | Spring Security + JWT (jjwt 0.11.5) | Stateless sessions. BCrypt-hashed passwords. Tokens carry `sub` (email), `role` and `uid` claims. A custom `JwtFilter` validates the Bearer token on each request |
| **Authorization** | Role-based access control | `RIDER`, `DRIVER` and `ADMIN` roles enforced with `@PreAuthorize("hasRole(...)")`. The user id always comes from the token, so users can only act on their own rides |
| **Token propagation** | Feign `RequestInterceptor` | `FeignClientInterceptorConfig` forwards the caller's `Authorization` header on downstream Feign calls |
| **Persistence** | Spring Data JPA, Hibernate, PostgreSQL 16 | **Database per service**: 6 separate databases, so no service reads another's tables |
| **Validation and errors** | Jakarta Bean Validation, `@RestControllerAdvice` | DTO validation (coordinates, phone, enums), consistent JSON errors with proper 400/401/403/404/409/503 codes |
| **API docs** | springdoc-openapi (Swagger UI) | `/swagger-ui.html` on each service, with Bearer auth support |
| **Observability** | Spring Boot Actuator | `/actuator/health`, circuit breaker health indicators, `/actuator/info` |
| **Domain logic** | Haversine distance and fare engine | Distance between pickup and drop, configurable base fare and per-km rate, a ride state machine, and conditional driver status updates so two rides can't take the same driver |
| **Testing** | JUnit 5, Mockito, `@DataJpaTest`, Spring Boot Test | Unit, repository, validation and integration tests, plus a live load-balancing test |
| **Containerization** | Docker (multi-stage builds), Docker Compose | Maven build stage → slim JRE runtime, non-root user, health checks, startup ordering |
| **CI/CD** | GitHub Actions, Docker Hub | Every push to `main` builds all 9 images in parallel (matrix) for `linux/amd64` and `linux/arm64` and pushes them to Docker Hub tagged `latest` and the commit SHA, with layer caching |
| **Frontend** | React 18, Vite, nginx | Minimal rider, driver and admin dashboards. nginx serves the build and proxies `/api` to the gateway |
| **Configuration** | Environment variables | Database credentials, JWT secret and Eureka URL come from env vars (`.env`). No secrets are committed |

---

## Services

| Service | Port | Responsibility | Database |
|---|---|---|---|
| **EurekaServer** | 8761 | Service registry and discovery | – |
| **ApiGateway** | 9000 | Single entry point, routing, load balancing | – |
| **UserService** | 9004 | Registration, login, JWT issuing, roles; the client-facing API for riders and drivers | `user_db` |
| **DriverService** | 9001 | Driver profiles and availability (`AVAILABLE` / `BUSY` / `OFFLINE`) | `driver_db` |
| **RideService** | 9003 | Ride booking and state machine, fare calculation (`/pricing`), ratings (`/ratings`) | `ride_db` |
| **PaymentService** | 9002 | Charges the fare when a ride completes, stores transactions | `payment_db` |
| **LocationService** | 9005 | Saved locations / geodata | `location_db` |
| **NotificationService** | 9006 | Ride status alerts to riders | `notification_db` |

---

## Ride lifecycle

```
REQUESTED ──accept──▶ ACCEPTED ──start──▶ IN_PROGRESS ──complete──▶ COMPLETED ──pay──▶ PAID
    │                    │
    └──────cancel────────┴──▶ CANCELLED
```

What happens across services:

1. **Book**: the rider calls `POST /users/rides/book`. UserService takes `uid` from the JWT and calls RideService through Feign. RideService computes the Haversine distance and the estimated fare.
2. **Accept**: the driver calls `PUT /users/rides/{id}/accept`. RideService calls **DriverService** (circuit breaker) to move the driver from `AVAILABLE` to `BUSY`, then notifies the rider.
3. **Complete**: RideService calls **PaymentService** (circuit breaker) to charge the final fare, so the ride becomes `PAID`. It then calls **DriverService** to set the driver back to `AVAILABLE`.
4. If PaymentService is down, the circuit breaker fallback leaves the ride `COMPLETED`, and the rider can retry with `PUT /users/rides/{id}/pay`.

---

## Running it

### Option 0: Pull the published images (no build)

The [GitHub Actions workflow](.github/workflows/docker-publish.yml) publishes every service to Docker Hub ([hub.docker.com/u/littleslup](https://hub.docker.com/u/littleslup)):

| Image |
|---|
| [`littleslup/urbanglide-eureka-server`](https://hub.docker.com/r/littleslup/urbanglide-eureka-server) |
| [`littleslup/urbanglide-api-gateway`](https://hub.docker.com/r/littleslup/urbanglide-api-gateway) |
| [`littleslup/urbanglide-user-service`](https://hub.docker.com/r/littleslup/urbanglide-user-service) |
| [`littleslup/urbanglide-driver-service`](https://hub.docker.com/r/littleslup/urbanglide-driver-service) |
| [`littleslup/urbanglide-ride-service`](https://hub.docker.com/r/littleslup/urbanglide-ride-service) |
| [`littleslup/urbanglide-payment-service`](https://hub.docker.com/r/littleslup/urbanglide-payment-service) |
| [`littleslup/urbanglide-location-service`](https://hub.docker.com/r/littleslup/urbanglide-location-service) |
| [`littleslup/urbanglide-notification-service`](https://hub.docker.com/r/littleslup/urbanglide-notification-service) |
| [`littleslup/urbanglide-frontend`](https://hub.docker.com/r/littleslup/urbanglide-frontend) |

```bash
git clone https://github.com/sufianabcy/urbanglide-microservices.git
cd urbanglide-microservices
docker compose pull
docker compose up -d --no-build
```

### Option 1: Docker Compose (recommended)

Requirements: Docker Desktop with about 4 GB of memory.

```bash
git clone https://github.com/sufianabcy/urbanglide-microservices.git
cd urbanglide-microservices
cp .env.example .env          # optional: set your own JWT_SECRET / DB password
docker compose up --build
```

| URL | What |
|---|---|
| http://localhost:3000 | React frontend |
| http://localhost:9000 | API Gateway |
| http://localhost:8761 | Eureka dashboard: 2 instances each of DRIVERSERVICE and RIDESERVICE |

The first start takes a few minutes, because Maven downloads dependencies inside the build containers. Services retry their Eureka registration, so give them about 30 seconds after they come up.

### Option 2: Run locally (IDE / Maven)

1. Start PostgreSQL on `localhost:5432` and create the databases in [`docker/postgres/init-databases.sql`](docker/postgres/init-databases.sql).
2. Start the services in this order: `EurekaServer` → `ApiGateway` → the rest:
   ```bash
   cd EurekaServer && ./mvnw spring-boot:run
   ```
3. Start the frontend:
   ```bash
   cd frontend && npm install && npm run dev   # http://localhost:5173
   ```

Every setting has a local default (`localhost`, `postgres/postgres`). Override it with the env vars `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `EUREKA_URL`.

To see load balancing locally, start a second instance on another port:

```bash
cd DriverService && ./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=9011
```

---

## API quick tour

Every call goes through the gateway on `:9000`.

```bash
# 1. Register a rider and a driver
curl -X POST localhost:9000/users/add -H 'Content-Type: application/json' \
  -d '{"email":"rider@demo.com","password":"pass123","role":"RIDER"}'
curl -X POST localhost:9000/users/add -H 'Content-Type: application/json' \
  -d '{"email":"driver@demo.com","password":"pass123","role":"DRIVER"}'

# 2. Log in. The response contains a JWT
curl -X POST localhost:9000/users/login -H 'Content-Type: application/json' \
  -d '{"email":"rider@demo.com","password":"pass123"}'

# 3. Book a ride as the rider
curl -X POST localhost:9000/users/rides/book -H "Authorization: Bearer $RIDER_TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"pickupLatitude":16.4419,"pickupLongitude":80.6226,"dropoffLatitude":16.4997,"dropoffLongitude":80.6563,"paymentMethod":"UPI"}'

# 4. As the driver: create a profile, go online, accept, start, complete
curl -X POST localhost:9000/users/drivers/profile -H "Authorization: Bearer $DRIVER_TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"name":"Ravi","phone":"9876543210","licenseNumber":"AP16-2024","vehicleDetails":"White Swift"}'
curl -X PUT "localhost:9000/users/drivers/status?status=AVAILABLE" -H "Authorization: Bearer $DRIVER_TOKEN"
curl -X PUT localhost:9000/users/rides/1/accept   -H "Authorization: Bearer $DRIVER_TOKEN"
curl -X PUT localhost:9000/users/rides/1/start    -H "Authorization: Bearer $DRIVER_TOKEN"
curl -X PUT localhost:9000/users/rides/1/complete -H "Authorization: Bearer $DRIVER_TOKEN"

# 5. The rider sees the ride as PAID and the payment record
curl localhost:9000/users/rides/my    -H "Authorization: Bearer $RIDER_TOKEN"
curl localhost:9000/users/payments/my -H "Authorization: Bearer $RIDER_TOKEN"
```

| Endpoint | Role | Description |
|---|---|---|
| `POST /users/add`, `POST /users/login` | public | Register / log in (returns JWT) |
| `GET /users/me` | any | Current user from the token |
| `POST /users/rides/book` | RIDER | Book a ride |
| `GET /users/rides/my` | RIDER | My rides |
| `PUT /users/rides/{id}/cancel` | RIDER | Cancel (REQUESTED / ACCEPTED only) |
| `PUT /users/rides/{id}/pay` | RIDER | Retry the payment of a completed ride |
| `GET /users/payments/my` | RIDER | My payments |
| `POST /users/drivers/profile` | DRIVER | Create driver profile |
| `PUT /users/drivers/status?status=` | DRIVER | Go `AVAILABLE` / `OFFLINE` |
| `GET /users/rides/open` | DRIVER | Open ride requests |
| `PUT /users/rides/{id}/accept \| start \| complete` | DRIVER | Drive the ride lifecycle |
| `GET /users/rides`, `GET /users/drivers` | ADMIN | Everything |

Unauthenticated calls get **401** and the wrong role gets **403**, both as JSON.

---

## Testing

```bash
cd UserService && ./mvnw test
```

| Service | Tests |
|---|---|
| UserService | `JwtUtilTest` (sign, parse, tamper and expiry), `UserServiceTest` (Mockito), `UserRepositoryTest`, `UserServiceIntegrationTest`, `LoadBalancingLiveTest` (calls hit 2 DriverService instances) |
| RideService | `RideServiceTest`, `FareServiceTest`, `RideStatusTest` (state transitions), `RideRepositoryTest` |
| DriverService | `DriverServiceTest`, `DriverRepositoryTest` |
| PaymentService | `PaymentServiceTest`, `PaymentRequestValidationTest`, `PaymentRepositoryTest` |

`LoadBalancingLiveTest` needs the stack running (Eureka plus 2 DriverService instances).

---

## Project structure

```
urbanglide-microservices/
├── EurekaServer/          # service registry
├── ApiGateway/            # Spring Cloud Gateway
├── UserService/           # auth, JWT, roles, client-facing orchestration (Feign)
├── DriverService/
├── RideService/           # rides, pricing, ratings, circuit breakers
├── PaymentService/
├── LocationService/
├── NotificationService/
├── frontend/              # React + Vite, served by nginx in Docker
├── docker/postgres/       # creates one database per service
├── .github/workflows/   # CI/CD: build and push images to Docker Hub
├── docker-compose.yml
└── .env.example
```

Each Java service follows the same layering: `controller → service → repository → entity`, with `dto`, `feign`, `configuration`, `security` and `exception` packages.

---

## Team and my role

UrbanGlide was built as a team project. **My part was RideService and DriverService**:

- **RideService**: ride booking and the ride state machine (`REQUESTED → ACCEPTED → IN_PROGRESS → COMPLETED → PAID`, plus `CANCELLED`), Haversine distance and fare calculation, and the OpenFeign clients to DriverService, PaymentService and NotificationService with Resilience4j circuit breakers and fallbacks.
- **DriverService**: driver profiles and availability (`AVAILABLE` / `BUSY` / `OFFLINE`), with conditional status updates so two rides can't take the same driver.
- Both run as **2 load-balanced instances**, registered in Eureka and reached through the API Gateway.

---

## License

MIT. See [LICENSE](LICENSE).
