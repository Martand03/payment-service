# 💳 Payment Service – Phase 1 (Idempotent Payment Creation)

This project is a **production-inspired payment service** built using **Java Spring Boot** and **PostgreSQL**.

The focus of this phase is to implement **correct and safe payment creation** using **idempotency**, similar to how real payment systems like **Stripe** or **Razorpay** work.

This is part of a **build-in-public learning journey**, starting simple and evolving step by step toward async processing and microservices.

---

## 🎯 What Is Implemented So Far

✅ Idempotent `POST /payments` API  
✅ Idempotency using **Idempotency-Key header**  
✅ Database as the **source of truth**  
✅ Protection against **duplicate requests & race conditions**  
✅ Production-style service layering

Async processing (RabbitMQ) will be added in the next phase.

---

## 🧠 Why Idempotency Matters in Payments

In real systems:
- Clients may retry requests
- Network calls may timeout
- APIs may be called multiple times accidentally

Without idempotency, this can lead to **duplicate charges**.

This service guarantees:

> **Same Order ID + Same Idempotency Key → Same Response (Always)**

---

## 🧾 API Contract

### Create Payment (Idempotent)

**Endpoint**
- Request
  - POST /payments
  -  >curl --location 'http://localhost:8085/payments' \
     --header 'Idempotency-Key: abc-123' \
     --header 'Content-Type: application/json' \
     --data '{
     "orderId": "ORD-1",
     "amount": 500,
     "currency": "INR"
     }'
- Response
  - > {
    "paymentId": "1e014ad9-4ce4-4e76-a2d7-5f2300b272d9",
    "status": "INITIATED"
    }
  
- 🔁 Sending the same request again with the same Idempotency-Key will return the same response, without creating a new payment.

---

## 🗃️ Database Design
- payments table
  - | Column            | Type      |
    | ----------------- | --------- |
    | id                | UUID      |
    | order_id          | VARCHAR   |
    | amount            | DECIMAL   |
    | currency          | VARCHAR   |
    | status            | VARCHAR   |
    | idempotency_key   | VARCHAR   |
    | response_snapshot | TEXT      |
    | created_at        | TIMESTAMP |

### 🔒Unique Constraint

- >UNIQUE (order_id, idempotency_key)

- This constraint is critical:

  - Protects against duplicate inserts

  - Works even if the app crashes

  - Safe for concurrent requests

  - Safe when multiple service instances are running

---

## 🔄 Payment Creation Flow

```
Client
  |
  |-- POST /payments (Idempotency-Key)
  |
  |-- Check if (orderId + idempotencyKey) exists
  |       |
  |       |-- YES → return stored response
  |       |
  |       |-- NO → create new payment
  |
  |-- Save payment with INITIATED status
  |-- Store response snapshot
  |
  |-- Return response to client
```
---

## 🛡️ Handling Race Conditions

- If two identical requests hit the service at the same time:

- Both try to insert a payment

  - One succeeds
  - One fails due to DB unique constraint

- Failed request fetches existing payment

- Stored response is returned

- This guarantees exactly-once payment creation.

## 🧱 Tech Stack

- Java 17
- Spring Boot 3
- Spring Web
- Spring Data JPA
- PostgreSQL
- Lombok

## 🧠 Key Engineering Concepts Demonstrated

- Idempotent API design

- Database-driven correctness

- Safe retry handling

- Race condition protection

- Clean service layering

- Production-first mindset

---

## 🔮 What’s Coming Next

- RabbitMQ async payment processing

- Payment status state machine

- Retry mechanism & DLQ

- Kafka-based event streaming

- Migration-ready microservice boundaries

---

## 👨‍💻 Author

### Built by Martand
- Java | Spring Boot
- Learning system design by building in public 🚀