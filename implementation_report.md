# Project Implementation Report - Online Food Order System

This report summarizes the design, implementation, integration, and verification of the **Online Food Order Processing System**.

---

## 1. Project Specifications

The system is constructed as a distributed, event-driven microservices architecture using the following specifications:
*   **Java version**: 26 (Oracle JDK 26)
*   **Spring Boot version**: 3.2.4
*   **Workflow Engine**: Camunda 7 (Embedded Engine, v7.20.0)
*   **Message Broker**: ActiveMQ (Embedded Classic Broker, JMS OpenWire protocol, v5.18.3)
*   **Databases**: MySQL 9.3 (separated database-per-service layout on local service `MySQL93`)
*   **Frontend**: React (Vite, Axios, and React Hooks)

---

## 2. Infrastructure & Port Mapping

| Service Name | Port | Description | Database Schema |
| :--- | :--- | :--- | :--- |
| **React Frontend** | `5173` | React Application server served via Vite | *None* |
| **Order Service** | `8081` | REST APIs for placing and viewing orders | `order_db` |
| **Payment Service** | `8082` | Microservice to process billing requests | `payment_db` |
| **Kitchen Service** | `8083` | Microservice to manage food prep status | `kitchen_db` |
| **Delivery Service** | `8084` | Microservice to assign and track couriers | `delivery_db1` |
| **Camunda Workflow** | `8080` | Camunda engine, Cockpit, and BPMN orchestration APIs | `camunda_db` |
| **ActiveMQ Broker** | `61616` / *N/A* | Message broker console and JMS queue listener | *None* |
| **MySQL Server** | `3306` | Local persistent database service | Shared Instance |

---

## 3. End-to-End Orchestrated Saga Flow

The system coordinates transactions across multiple isolated databases using the **Orchestrated Saga Pattern**:

```
[React Frontend] (Post Order)
      │
      ▼
[Order Service] (Persist PLACED order)
      │
      ▼ (Publish JSON event)
[ActiveMQ (order.created)]
      │
      ▼ (JMS Listener starts workflow instance)
[Camunda Workflow Engine]
      │
      ├─► [Payment Delegate] ──REST──► [Payment Service] (70/30 Success Simulator)
      │                                       │
      ▼ (Gateway Checks paymentSuccess)      ▼ (Persists to payment_db)
      │
      ├─► [Kitchen Delegate] ──REST───► [Kitchen Service] (Creates Ticket, Status READY)
      │                                       │
      ▼                                       ▼ (Persists to kitchen_db)
      │
      ├─► [Delivery Delegate] ──REST──► [Delivery Service] (Assigns Driver, Status DELIVERED)
      │                                       │
      ▼                                       ▼ (Persists to delivery_db1)
      │
      └─► [Update Status Delegate] ─REST─► [Order Service] (Updates status to DELIVERED or CANCELLED)
                                              │
                                              ▼ (Persists to order_db)
```

---

## 4. Key Implementation Highlights

1.  **Strict Client-Side Validation**:
    The React `OrderForm` includes custom validation hooks ensuring `customerName` and `foodItem` are at least 2 characters, and `amount` is a valid positive number greater than 0.
2.  **Robust Exception Handling & Retries**:
    Java delegates catch RestClientExceptions (e.g. timeout, service offline) and either throw BpmnErrors to trigger compensation branches (Saga rollback) or rethrow exceptions to trigger automated Camunda engine job retries.
3.  **Cross-Origin Resource Sharing (CORS)**:
    Enabled `@CrossOrigin` on the Order Service controllers to permit secure, cross-origin web browser API access from the Vite frontend.
4.  **Database Migration**:
    Migrated the Delivery service schema successfully from `delivery_db` to `delivery_db1` per configuration requirements.

---

## 5. Vibe Coding Fixes & Modifications

We resolved several key runtime compatibility issues to successfully run the services locally:
*   **JMS Legacy Namespace Fix**: Added `javax.jms-api` (v2.0.1) dependency to `food-order-workflow/pom.xml`. This resolved a `ClassNotFoundException: javax.jms.JMSException` thrown by ActiveMQ Classic's `BrokerService` under Spring Boot 3.2.4 (which uses the `jakarta.*` namespace by default).
*   **Camunda Auto-Deployment Fix**: Removed `@EnableProcessApplication` from the main `WorkflowApplication` class. This allowed the Camunda Spring Boot starter to successfully scan and automatically deploy the BPMN files inside `resources/bpmn/` without throwing a `NullValueException` due to a missing `processes.xml` descriptor.
*   **BPMN Standard Corrections**:
    *   Added `camunda:historyTimeToLive="180"` to the process definition to meet Camunda 7.20+'s strict TTL requirements.
    *   Removed the condition expression on the `default` outgoing path of the Exclusive Gateway (`Gateway_PaymentCheck`), resolving a BPMN 2.0 parser validation error.
*   **Spring Boot 3.2 Parameter Resolution Fix**: Updated `OrderController.java` to explicitly declare query parameter and path variable names (e.g. `@PathVariable("id")` and `@RequestParam("status")`). This prevented `IllegalArgumentException` arising from Spring Boot 3.2+'s deprecated local parameter name reflection.

---

## 6. Project Artifacts Directory

All final project deliverables are saved and accessible:
-   **API Low-Level Design**: [api_lld.md](file:///c:/Users/mrwis/Downloads/live%20order%20food/api_lld.md)
-   **Database Schema Design**: [database_design.md](file:///c:/Users/mrwis/Downloads/live%20order%20food/database_design.md)
-   **Screenshots & UI Video**: [screenshots.md](file:///c:/Users/mrwis/Downloads/live%20order%20food/screenshots.md)
-   **Complete Successful Execution Logs**: [execution_logs.md](file:///c:/Users/mrwis/Downloads/live%20order%20food/execution_logs.md)
