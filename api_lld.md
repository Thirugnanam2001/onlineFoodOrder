# API Low-Level Design (LLD) - Online Food Order Processing System

This document specifies the Low-Level Design (LLD) for the REST APIs across all services in the Online Food Order Processing System.

---

## 1. Order Service APIs

### A. Place Order
*   **Method / Endpoint**: `POST /api/orders`
*   **Description**: Creates a new food order in the system. Triggers an `OrderCreatedEvent` to ActiveMQ.
*   **Request Body**:
    ```json
    {
      "customerName": "John Doe",
      "item": "Gourmet Pizza",
      "amount": 500.00
    }
    ```
*   **Response Body (`201 Created`)**:
    ```json
    {
      "id": "e43b18d2-43b6-455b-80df-56ad8ffb19f0",
      "customerName": "John Doe",
      "item": "Gourmet Pizza",
      "amount": 500.00,
      "status": "PLACED",
      "createdAt": "2026-06-12T23:25:00.123456",
      "updatedAt": "2026-06-12T23:25:00.123456"
    }
    ```
*   **Error Codes**:
    *   `400 Bad Request`: Validation failed (e.g. missing name, invalid amount).

### B. Get All Orders
*   **Method / Endpoint**: `GET /api/orders`
*   **Description**: Returns all orders in the system, sorted newest to oldest.
*   **Response Body (`200 OK`)**:
    ```json
    [
      {
        "id": "e43b18d2-43b6-455b-80df-56ad8ffb19f0",
        "customerName": "John Doe",
        "item": "Gourmet Pizza",
        "amount": 500.00,
        "status": "DELIVERED",
        "createdAt": "2026-06-12T23:25:00.123456",
        "updatedAt": "2026-06-12T23:25:35.789123"
      }
    ]
    ```

### C. Get Order By ID
*   **Method / Endpoint**: `GET /api/orders/{id}`
*   **Description**: Fetch detailed status for a specific order.
*   **Response Body (`200 OK`)**:
    ```json
    {
      "id": "e43b18d2-43b6-455b-80df-56ad8ffb19f0",
      "customerName": "John Doe",
      "item": "Gourmet Pizza",
      "amount": 500.00,
      "status": "DELIVERED",
      "createdAt": "2026-06-12T23:25:00.123456",
      "updatedAt": "2026-06-12T23:25:35.789123"
    }
    ```
*   **Error Codes**:
    *   `404 Not Found`: Order ID does not exist in the database.

### D. Update Order Status
*   **Method / Endpoint**: `PUT /api/orders/{id}/status`
*   **Description**: Updates the status of an existing order. Called by Camunda workflow delegates.
*   **Query Parameters**:
    *   `status` (String, required): e.g., `DELIVERED` or `CANCELLED`
*   **Response Body (`200 OK`)**:
    ```json
    {
      "id": "e43b18d2-43b6-455b-80df-56ad8ffb19f0",
      "customerName": "John Doe",
      "item": "Gourmet Pizza",
      "amount": 500.00,
      "status": "DELIVERED",
      "createdAt": "2026-06-12T23:25:00.123456",
      "updatedAt": "2026-06-12T23:25:35.789123"
    }
    ```
*   **Error Codes**:
    *   `404 Not Found`: Order ID does not exist.
    *   `400 Bad Request`: Invalid status value.

---

## 2. Payment Service APIs

### A. Process Payment
*   **Method / Endpoint**: `POST /payments/process`
*   **Description**: Simulates credit card processing (70% success, 30% failure) and persists transaction.
*   **Request Body**:
    ```json
    {
      "orderId": "e43b18d2-43b6-455b-80df-56ad8ffb19f0",
      "amount": 500.00
    }
    ```
*   **Response Body (`200 OK`)**:
    ```json
    {
      "status": "SUCCESS"
    }
    ```
    *(or `"status": "FAILURE"`)*
*   **Error Codes**:
    *   `400 Bad Request`: Missing parameter.

---

## 3. Kitchen Service APIs

### A. Prepare Food Ticket
*   **Method / Endpoint**: `POST /kitchen/prepare`
*   **Description**: Creates and schedules a food preparation ticket.
*   **Request Body**:
    ```json
    {
      "orderId": "e43b18d2-43b6-455b-80df-56ad8ffb19f0"
    }
    ```
*   **Response Body (`200 OK`)**:
    ```json
    {
      "ticketId": "9d854df1-8e99-4d6d-88b1-2a2cd2fbc8db",
      "orderId": "e43b18d2-43b6-455b-80df-56ad8ffb19f0",
      "status": "READY"
    }
    ```

---

## 4. Delivery Service APIs

### A. Start Delivery Dispatch
*   **Method / Endpoint**: `POST /delivery/start`
*   **Description**: Assigns a mock driver and triggers immediate dispatch for delivered status.
*   **Request Body**:
    ```json
    {
      "orderId": "e43b18d2-43b6-455b-80df-56ad8ffb19f0",
      "deliveryAddress": "123 Main Street"
    }
    ```
*   **Response Body (`200 OK`)**:
    ```json
    {
      "id": "189fd7bc-6cd2-4c91-bd81-3abcdc56d987",
      "orderId": "e43b18d2-43b6-455b-80df-56ad8ffb19f0",
      "driverId": "driver-9273ad12",
      "status": "DELIVERED"
    }
    ```

---

## 5. Global Error Handling Structure

All REST APIs return a standard error body upon throwing unchecked exceptions:

```json
{
  "timestamp": "2026-06-12T23:25:10.456Z",
  "status": 500,
  "error": "Internal Server Error",
  "message": "Detailed error log message description goes here",
  "path": "/api/orders/invalid-uuid"
}
```
