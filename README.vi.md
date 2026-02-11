
# 🛒 Dự án E-commerce Microservices (gRPC)

📘 [English version](README.md)

---

## 🏗️ Sơ đồ kiến trúc (Architecture Diagram)

```mermaid
flowchart LR
    Client[Client Web / Mobile]
    Gateway[API Gateway]
    
    UserSvc[User Service<br/>gRPC]
    ProductSvc[Product Service<br/>gRPC]
    CartSvc[Cart Service<br/>WebFlux]
    OrderSvc[Order Service<br/>gRPC]
    InventorySvc[Inventory Service<br/>gRPC]
    PaymentSvc[Payment Service<br/>gRPC]

    DB1[(User DB)]
    DB2[(Product DB)]
    DB3[(Cart DB)]
    DB4[(Order DB)]
    DB5[(Inventory DB)]
    DB6[(Payment DB)]

    Client --> Gateway
    Gateway --> UserSvc
    Gateway --> ProductSvc
    Gateway --> CartSvc
    Gateway --> OrderSvc

    OrderSvc --> InventorySvc
    OrderSvc --> PaymentSvc
    OrderSvc --> CartSvc
    OrderSvc --> ProductSvc

    UserSvc --> DB1
    ProductSvc --> DB2
    CartSvc --> DB3
    OrderSvc --> DB4
    InventorySvc --> DB5
    PaymentSvc --> DB6
```

---

## 🔁 Sequence Diagram – Luồng Checkout (Saga Orchestration)

```mermaid
sequenceDiagram
    autonumber

    participant Client as Khách hàng
    participant Gateway as API Gateway
    participant Cart as Dịch vụ Giỏ hàng
    participant Order as Dịch vụ Đơn hàng
    participant Inventory as Dịch vụ Kho
    participant Payment as Dịch vụ Thanh toán
    participant Kafka as Kafka Broker

    %% ============ KHÁCH HÀNG CHECKOUT ============
    Client ->> Gateway: Gửi yêu cầu checkout
    activate Gateway

    Gateway ->> Cart: Lấy giỏ hàng (userId)
    Cart -->> Gateway: Danh sách sản phẩm

    Gateway ->> Order: Tạo đơn hàng (checkout)
    activate Order
    Order ->> Order: Tạo đơn hàng (PENDING)
    Order -->> Gateway: Trả về orderId + PENDING
    deactivate Order

    Gateway -->> Client: Trả về orderId + PENDING
    deactivate Gateway

    %% ============ KIỂM TRA TỒN KHO ============
    Order ->> Kafka: Publish sự kiện OrderItems

    Kafka ->> Inventory: Consume OrderItems
    activate Inventory

    alt Không đủ hàng
        Inventory ->> Kafka: Publish OrderCancel
        Kafka ->> Order: Consume OrderCancel
        activate Order
        Order ->> Order: Cập nhật trạng thái = CANCELLED
        deactivate Order

    else Đủ hàng
        Inventory ->> Kafka: Publish PaymentRequest
    end
    deactivate Inventory

    %% ============ THANH TOÁN ============
    Kafka ->> Payment: Consume PaymentRequest
    activate Payment

    alt Thanh toán THÀNH CÔNG
        Payment ->> Kafka: Publish PaymentSuccess

        par Cập nhật đơn hàng & trừ kho
            Kafka ->> Order: PaymentSuccess
            activate Order
            Order ->> Order: Cập nhật trạng thái = CONFIRMED
            deactivate Order

            Kafka ->> Inventory: PaymentSuccess
            activate Inventory
            Inventory ->> Inventory: Trừ số lượng tồn kho
            deactivate Inventory
        end

    else Thanh toán THẤT BẠI
        Payment ->> Kafka: Publish PaymentFailed

        par Hoàn tác (Rollback)
            Kafka ->> Order: PaymentFailed
            activate Order
            Order ->> Order: Cập nhật trạng thái = CANCELLED
            deactivate Order

            Kafka ->> Inventory: PaymentFailed
            activate Inventory
            Inventory ->> Inventory: Khôi phục số lượng tồn kho
            deactivate Inventory
        end
    end
    deactivate Payment

```

---

## 🚀 Công nghệ sử dụng

- Java 21
- Spring Boot 3.4.12
- Gradle
- gRPC
- Spring WebFlux
- PostgreSQL / MySQL
- Docker & Docker Compose
