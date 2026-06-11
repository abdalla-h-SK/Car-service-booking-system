# Car Service Booking System

A Spring Boot application for booking car service appointments, with role-based access, real-time notifications, and a Thymeleaf frontend.

## Tech Stack

- **Java 21** / Spring Boot 3.5
- **PostgreSQL** — primary database
- **Keycloak** — authentication & authorization (JWT / OAuth2 resource server)
- **WebSocket (STOMP)** — real-time notifications
- **Thymeleaf** — server-side rendered frontend
- **Lombok**, **Spring Validation**, **Spring Data JPA**

## Features

- Book appointments with a specific mechanic and car service type
- Mechanic schedule management (admin-controlled)
- Slot availability checks with conflict detection
- Appointment status tracking
- Real-time notifications via WebSocket
- Role-based access: admin panel, mechanic panel, and customer views
- Paginated appointment listing

## Prerequisites

- Java 21
- Maven
- Docker & Docker Compose (for Keycloak)
- PostgreSQL running locally on port `5432`

## Getting Started

**1. Start Keycloak**
```bash
docker compose up -d
```
Keycloak will be available at `http://localhost:9090`. Create a realm named `car-service-booking-system` and a client with ID `csbs`.

**2. Configure environment**

Copy `.env` and fill in your values:
```env
DB_URL=jdbc:postgresql://localhost:5432/car_service_booking_system
DB_USERNAME=postgres
DB_PASSWORD=your_password

KEYCLOAK_ISSUER_URI=http://localhost:9090/realms/car-service-booking-system
JWT_RESOURCE_ID=csbs
JWT_PRINCIPAL_ATTRIBUTE=preferred_username
```

**3. Run the application**
```bash
./mvnw spring-boot:run
```

The app starts on `http://localhost:8080`.

## Project Structure

```
src/main/java/com/cars/car_service_booking_system/
├── config/          # Security, WebSocket, audit config
├── controller/      # REST + view controllers
├── dto/             # Request/response DTOs
├── entity/          # JPA entities (Appointment, Mechanic, CarService, MechanicSchedule)
├── exception/       # Global exception handling
├── keycloak/        # JWT authentication converter
├── repository/      # Spring Data repositories
├── service/         # Business logic
└── utils/           # Notification utilities
```

## Notes

- `ddl-auto` is set to `create-drop` — the schema is recreated on every restart. Switch to `validate` or `update` for persistence across restarts.
- A `DataInitializer` seeds initial data on startup.
- Booking is restricted to dates within the next 30 days; past dates are rejected.
