# Database Design - Online Food Order Processing System

This document specifies the database schemas and structure for the Online Food Order Processing System.

---

## 1. Schema Partitioning (Database-per-Service)

To enforce logical separation and microservice independence, the data is partitioned across five MySQL schemas:

```
MySQL Instance (Port 3306)
 ├── order_db
 ├── payment_db
 ├── kitchen_db
 ├── delivery_db1
 └── camunda_db
```

---

## 2. Entity-Relationship (ER) Diagram

```mermaid
erDiagram
    %% --- Order Database ---
    subgraph "Order Database (order_db)"
        ORDERS {
            varchar id PK "UUID"
            varchar customer_name
            varchar item
            decimal amount
            varchar status
            timestamp created_at
            timestamp updated_at
        }
    end

    %% --- Payment Database ---
    subgraph "Payment Database (payment_db)"
        PAYMENTS {
            varchar id PK "UUID"
            varchar order_id UK "Correlation ID"
            varchar transaction_id UK
            decimal amount
            varchar status
            varchar payment_method
            timestamp created_at
        }
    end

    %% --- Kitchen Database ---
    subgraph "Kitchen Database (kitchen_db)"
        KITCHEN_TICKETS {
            varchar id PK "UUID"
            varchar order_id UK "Correlation ID"
            varchar status
            timestamp created_at
            timestamp completed_at
        }
        TICKET_ITEMS {
            bigint id PK "Auto Increment"
            varchar ticket_id FK
            varchar menu_item_id
            int quantity
        }
    end

    %% --- Delivery Database ---
    subgraph "Delivery Database (delivery_db1)"
        DELIVERIES {
            varchar id PK "UUID"
            varchar order_id UK "Correlation ID"
            varchar driver_id
            varchar delivery_address
            varchar status
            timestamp dispatched_at
            timestamp delivered_at
        }
    end

    %% Logical Relationships
    ORDERS ||..|| PAYMENTS : "Logical Link (order_id)"
    ORDERS ||..|| KITCHEN_TICKETS : "Logical Link (order_id)"
    ORDERS ||..|| DELIVERIES : "Logical Link (order_id)"
    KITCHEN_TICKETS ||--o{ TICKET_ITEMS : "Contains"
```

---

## 3. Detailed Table Dictionary

### A. Order Database (`order_db`)

#### Table: `orders`
Defines the client order, purchased items, total price, and processing state.
*   `id`: `VARCHAR(36)` - Primary Key (UUID generated in Order Service).
*   `customer_name`: `VARCHAR(255)` - Customer's name.
*   `item`: `VARCHAR(255)` - Name of food item.
*   `amount`: `DECIMAL(10,2)` - Order billing cost.
*   `status`: `VARCHAR(32)` - Core order status (e.g. `PLACED`, `PAID`, `PREPARING`, `READY_FOR_DELIVERY`, `DELIVERED`, `CANCELLED`).
*   `created_at`: `TIMESTAMP` - Automatic insertion timestamp.
*   `updated_at`: `TIMESTAMP` - Automatic modification update timestamp.
*   **Indexes**:
    *   `idx_status` (Non-unique on `status`) for fast dashboard aggregation.

---

### B. Payment Database (`payment_db`)

#### Table: `payments`
Tracks transactions completed via mock payment services.
*   `id`: `VARCHAR(36)` - Primary Key.
*   `order_id`: `VARCHAR(36)` - Unique Key (Logical cross-reference ID to `order_db.orders.id`).
*   `transaction_id`: `VARCHAR(255)` - Unique transaction token returned by the gateway.
*   `amount`: `DECIMAL(10,2)` - Sum processed.
*   `status`: `VARCHAR(32)` - Status (`PENDING`, `COMPLETED`, `FAILED`, `REFUNDED`).
*   `payment_method`: `VARCHAR(32)` - e.g. `CREDIT_CARD`.
*   `created_at`: `TIMESTAMP` - Time of processing.
*   **Indexes**:
    *   `uq_order_id` (Unique index on `order_id`).
    *   `idx_status` (Non-unique index on `status`).

---

### C. Kitchen Database (`kitchen_db`)

#### Table: `kitchen_tickets`
Tracks preparation stages inside the restaurant kitchen.
*   `id`: `VARCHAR(36)` - Primary Key.
*   `order_id`: `VARCHAR(36)` - Correlation Unique ID.
*   `status`: `VARCHAR(32)` - Status (`RECEIVED`, `PREPARING`, `READY`, `REJECTED`).
*   `created_at`: `TIMESTAMP` - Ticket receipt time.
*   `completed_at`: `TIMESTAMP` - Preparation completion time.

#### Table: `ticket_items`
Lists individual dishes to compile for a ticket.
*   `id`: `BIGINT` - Primary Key (Auto-Incrementing).
*   `ticket_id`: `VARCHAR(36)` - Foreign Key pointing to `kitchen_tickets(id)`.
*   `menu_item_id`: `VARCHAR(36)` - Food identifier.
*   `quantity`: `INT` - Count of items to prepare.

---

### D. Delivery Database (`delivery_db1`)

#### Table: `deliveries`
Defines courier logs, transit addresses, and delivery completions.
*   `id`: `VARCHAR(36)` - Primary Key.
*   `order_id`: `VARCHAR(36)` - Correlation Unique ID.
*   `driver_id`: `VARCHAR(36)` - Driver assignment reference.
*   `delivery_address`: `VARCHAR(500)` - Full destination delivery address.
*   `status`: `VARCHAR(32)` - Delivery progress state (e.g. `DELIVERED`).
*   `dispatched_at`: `TIMESTAMP` - Outbound dispatch time.
*   `delivered_at`: `TIMESTAMP` - Drop-off completion time.
