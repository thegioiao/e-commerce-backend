# gRPC E-Commerce Microservices

## 1. About Me & Why This Project?
Software Engineer with 10 years at Zalora, bridging Data Engineering and Backend Development.

Started my career in BI and large-scale data systems before transitioning into backend engineering with Java Spring Boot. This journey shaped my strong system thinking, deep SQL expertise, and performance optimization skills.

I build microservices, REST/gRPC APIs, and transaction-safe systems with a strong focus on scalability, data integrity, and efficient database design.

Combining data-first thinking with modern backend architecture, I design systems that are both technically robust and business-aware.


## 2. Project Overview
This project is an E-commerce system built with a Microservices Architecture. It focuses on handling high-traffic business flows like Order placement, Inventory management, and Payments.

### Key Technical Features:

- **Synchronous Communication:** Internal service calls via gRPC for low latency.

- **Asynchronous Events:** Event-driven architecture using Apache Kafka.

- **Data Consistency:** Implementation of the Saga Pattern (with compensation logic) to handle distributed transactions.

- **Security:** JWT Authentication and secure inter-service communication.

- **Database Optimization:** Schema designs optimized for performance based on my Data Engineering background.

------------------------------------------------------------------------

## 3. High-Level Architecture

### 3.1 Core Services

  **user-service**           User management, roles, permissions, JWT
                             authentication

  **product-service**        Product, category, variant, and image
                             management

  **cart-service**           User shopping cart management

  **order-service**          Order lifecycle and Saga orchestration

  **inventory-service**      Stock reservation and compensation

  **payment-service**        Payment processing and transaction
                             management
  -----------------------------------------------------------------------

### 3.2 Communication

-   **gRPC**: synchronous calls (Gateway → internal services)
-   **Kafka**: asynchronous event streaming
-   **Database per Service**

------------------------------------------------------------------------

## 4. Technology Stack

-   Java 21
-   Spring Boot
-   gRPC / grpc-java
-   Spring Data JPA
-   Kafka
-   Redis
-   PostgreSQL / MySQL / MongoDB
-   Flyway
-   Docker & Docker Compose
-   Gradle

------------------------------------------------------------------------

## 5. Checkout Saga Flow (Kafka)

The checkout process is implemented using a **Kafka-based Saga pattern**
with compensation logic to ensure data consistency across services.

### 5.1 Checkout & Payment Saga Sequence

``` mermaid
sequenceDiagram
    autonumber

    participant Client as Customer
    participant Gateway as API Gateway
    participant Cart as Cart Service
    participant Order as Order Service
    participant Inventory as Inventory Service
    participant Payment as Payment Service
    participant Kafka as Kafka Broker

    %% ============ CUSTOMER CHECKOUT ============
    Client ->> Gateway: Send checkout request
    activate Gateway

    Gateway ->> Cart: Get cart (userId)
    Cart -->> Gateway: Product list

    Gateway ->> Order: Create order (checkout)
    activate Order
    Order ->> Order: Create order (PENDING)
    Order -->> Gateway: Return orderId + PENDING
    deactivate Order

    Gateway -->> Client: Return orderId + PENDING
    deactivate Gateway

    %% ============ INVENTORY VALIDATION ============
    Order ->> Kafka: Publish OrderItems event

    Kafka ->> Inventory: Consume OrderItems
    activate Inventory

    alt Insufficient stock
        Inventory ->> Kafka: Publish OrderCancel event
        Kafka ->> Order: Consume OrderCancel
        activate Order
        Order ->> Order: Update status = CANCELLED
        deactivate Order

    else Stock available
        Inventory ->> Kafka: Publish PaymentRequest event
    end
    deactivate Inventory

    %% ============ PAYMENT PROCESSING ============
    Kafka ->> Payment: Consume PaymentRequest
    activate Payment

    alt Payment SUCCESS
        Payment ->> Kafka: Publish PaymentSuccess

        par Order update & stock deduction
            Kafka ->> Order: PaymentSuccess
            activate Order
            Order ->> Order: Update status = CONFIRMED
            deactivate Order

            Kafka ->> Inventory: PaymentSuccess
            activate Inventory
            Inventory ->> Inventory: Deduct stock quantity
            deactivate Inventory
        end

    else Payment FAILED
        Payment ->> Kafka: Publish PaymentFailed

        par Compensation (Rollback)
            Kafka ->> Order: PaymentFailed
            activate Order
            Order ->> Order: Update status = CANCELLED
            deactivate Order

            Kafka ->> Inventory: PaymentFailed
            activate Inventory
            Inventory ->> Inventory: Restore stock quantity
            deactivate Inventory
        end
    end
    deactivate Payment
```

------------------------------------------------------------------------

## 6. Reliability & Best Practices

-   Manual Kafka acknowledgment (ACK)
-   Retry with backoff & Dead Letter Topics (DLT)
-   Idempotent Kafka consumers
-   Saga compensation logic
-   No direct database access across services

------------------------------------------------------------------------

## 7. Running the Project

### Local Development

``` bash
./gradlew clean
./gradlew spotlessApply :common:build
./gradlew :user-service:bootRun
./gradlew :order-service:bootRun
```

### Docker Deployment

``` bash
docker-compose -f docker-compose.infra up -d --build
docker-compose -f docker-compose.prod up -d --build
```

------------------------------------------------------------------------

## 8. Contact

**Tran Quang Phuc** -- Backend Developer (Java, Spring, Microservices)
