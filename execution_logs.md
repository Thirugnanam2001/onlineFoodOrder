# System Execution Logs - Online Food Order Processing System

Below is the complete trace showing a successful order processing sequence across all services, ActiveMQ broker, and the Camunda workflow orchestrator, followed by a payment failure rollback sequence.

---

## 1. Successful Order Flow (Charlie - Order ID: `3ab4fd5d-92ac-49f4-b40a-0e3230748b64`)

```log
--- [2026-06-14 15:59:50] ORDER CREATION INITIATED ---
2026-06-14T15:59:50.295+05:30  INFO 11088 --- [order-service] [nio-8081-exec-5] c.foodorder.order.util.StructuredLogger  : [OrderService] Order #3ab4fd5d-92ac-49f4-b40a-0e3230748b64 - CREATE - PLACED
2026-06-14T15:59:50.295+05:30  INFO 11088 --- [order-service] [nio-8081-exec-5] c.f.order.messaging.OrderEventProducer   : [OrderService] Order #3ab4fd5d-92ac-49f4-b40a-0e3230748b64 - Event Published

--- [2026-06-14 15:59:50] ACTIVEMQ CONSUMPTION & WORKFLOW LAUNCH ---
2026-06-14T15:59:50.297+05:30  INFO 33552 --- [food-order-workflow] [ntContainer#0-1] c.f.w.messaging.OrderCreatedListener     : [WorkflowService] Message consumed from queue 'order.created' for Order ID: 3ab4fd5d-92ac-49f4-b40a-0e3230748b64
2026-06-14T15:59:50.310+05:30  INFO 33552 --- [food-order-workflow] [ntContainer#0-1] c.f.workflow.delegate.PaymentDelegate    : [PaymentDelegate] Executing payment task for Order ID: 3ab4fd5d-92ac-49f4-b40a-0e3230748b64, Amount: 550.0

--- [2026-06-14 15:59:50] PAYMENT PROCESSING (SUCCESS PATH) ---
2026-06-14T15:59:50.329+05:30  INFO 25428 --- [payment-service] [io-8082-exec-10] c.f.payment.service.PaymentService       : [PaymentService] Processing payment for Order ID: 3ab4fd5d-92ac-49f4-b40a-0e3230748b64, Amount: 550.0
2026-06-14T15:59:50.334+05:30  INFO 25428 --- [payment-service] [io-8082-exec-10] c.f.payment.service.PaymentService       : [PaymentService] Saved payment record for Order ID: 3ab4fd5d-92ac-49f4-b40a-0e3230748b64 with status: COMPLETED
2026-06-14T15:59:50.335+05:30  INFO 25428 --- [payment-service] [io-8082-exec-10] c.f.payment.util.StructuredLogger        : [PaymentService] Order #3ab4fd5d-92ac-49f4-b40a-0e3230748b64 - PAYMENT - SUCCESS
2026-06-14T15:59:50.360+05:30  INFO 33552 --- [food-order-workflow] [ntContainer#0-1] c.f.workflow.delegate.PaymentDelegate    : [PaymentDelegate] Received API response status: 'SUCCESS' for Order ID: 3ab4fd5d-92ac-49f4-b40a-0e3230748b64

--- [2026-06-14 15:59:50] KITCHEN TICKET PREPARATION ---
2026-06-14T15:59:50.363+05:30  INFO 33552 --- [food-order-workflow] [ntContainer#0-1] c.f.workflow.delegate.KitchenDelegate    : [KitchenDelegate] Invoking Kitchen Service to prepare Order ID: 3ab4fd5d-92ac-49f4-b40a-0e3230748b64
2026-06-14T15:59:50.376+05:30  INFO 28740 --- [kitchen-service] [nio-8083-exec-5] c.f.kitchen.service.KitchenService       : [KitchenService] Initiating food preparation for Order ID: 3ab4fd5d-92ac-49f4-b40a-0e3230748b64
2026-06-14T15:59:50.380+05:30  INFO 28740 --- [kitchen-service] [nio-8083-exec-5] c.f.kitchen.service.KitchenService       : [KitchenService] Saved kitchen ticket ID: 4cbf732d-7a32-40a5-9574-b018a62d9423 for Order ID: 3ab4fd5d-92ac-49f4-b40a-0e3230748b64 with status: READY
2026-06-14T15:59:50.381+05:30  INFO 28740 --- [kitchen-service] [nio-8083-exec-5] c.f.kitchen.util.StructuredLogger        : [KitchenService] Order #3ab4fd5d-92ac-49f4-b40a-0e3230748b64 - PREPARATION - READY
2026-06-14T15:59:50.405+05:30  INFO 33552 --- [food-order-workflow] [ntContainer#0-1] c.f.workflow.delegate.KitchenDelegate    : [KitchenDelegate] Kitchen ticket generated: 4cbf732d-7a32-40a5-9574-b018a62d9423 with status: READY for Order: 3ab4fd5d-92ac-49f4-b40a-0e3230748b64

--- [2026-06-14 15:59:50] DELIVERY DISPATCH & DRIVER ASSIGNMENT ---
2026-06-14T15:59:50.409+05:30  INFO 33552 --- [food-order-workflow] [ntContainer#0-1] c.f.workflow.delegate.DeliveryDelegate   : [DeliveryDelegate] Invoking Delivery Service for Order ID: 3ab4fd5d-92ac-49f4-b40a-0e3230748b64
2026-06-14T15:59:50.424+05:30  INFO 32844 --- [delivery-service] [nio-8084-exec-2] c.f.delivery.service.DeliveryService     : [DeliveryService] Starting delivery process for Order ID: 3ab4fd5d-92ac-49f4-b40a-0e3230748b64
2026-06-14T15:59:50.428+05:30  INFO 32844 --- [delivery-service] [nio-8084-exec-2] c.f.delivery.service.DeliveryService     : [DeliveryService] Delivery complete. Assigned driver driver-8791bade to Order ID 3ab4fd5d-92ac-49f4-b40a-0e3230748b64, delivery record: eb3affad-78f6-402c-924c-3d5e724c227d
2026-06-14T15:59:50.429+05:30  INFO 32844 --- [delivery-service] [nio-8084-exec-2] c.f.delivery.util.StructuredLogger       : [DeliveryService] Order #3ab4fd5d-92ac-49f4-b40a-0e3230748b64 - DELIVERY - DELIVERED
2026-06-14T15:59:50.454+05:30  INFO 33552 --- [food-order-workflow] [ntContainer#0-1] c.f.workflow.delegate.DeliveryDelegate   : [DeliveryDelegate] Delivery status for Order 3ab4fd5d-92ac-49f4-b40a-0e3230748b64: DELIVERED, Delivery ID: eb3affad-78f6-402c-924c-3d5e724c227d

--- [2026-06-14 15:59:50] FINAL ORDER DATABASE UPDATE ---
2026-06-14T15:59:50.499+05:30  INFO 33552 --- [food-order-workflow] [ntContainer#0-1] c.f.workflow.delegate.DeliveryDelegate   : [DeliveryDelegate] Order status updated to DELIVERED for Order ID: 3ab4fd5d-92ac-49f4-b40a-0e3230748b64
2026-06-14T15:59:50.686+05:30  INFO 33552 --- [food-order-workflow] [ntContainer#0-1] c.f.w.messaging.OrderCreatedListener     : [WorkflowService] Process instance started: f949fbcc-67db-11f1-ba59-00155d37e503 with Business Key (Order ID): 3ab4fd5d-92ac-49f4-b40a-0e3230748b64
```

---

## 2. Failed Order Flow (Bob - Order ID: `ef43c90f-da91-46e2-bfe7-579c96269e51`)

```log
--- [2026-06-14 15:59:01] ORDER CREATION INITIATED ---
2026-06-14T15:59:01.874+05:30  INFO 11088 --- [order-service] [io-8081-exec-10] c.foodorder.order.util.StructuredLogger  : [OrderService] Order #ef43c90f-da91-46e2-bfe7-579c96269e51 - CREATE - PLACED
2026-06-14T15:59:01.874+05:30  INFO 11088 --- [order-service] [io-8081-exec-10] c.f.order.messaging.OrderEventProducer   : [OrderService] Order #ef43c90f-da91-46e2-bfe7-579c96269e51 - Event Published

--- [2026-06-14 15:59:01] ACTIVEMQ CONSUMPTION & WORKFLOW LAUNCH ---
2026-06-14T15:59:01.881+05:30  INFO 33552 --- [food-order-workflow] [ntContainer#0-1] c.f.w.messaging.OrderCreatedListener     : [WorkflowService] Message consumed from queue 'order.created' for Order ID: ef43c90f-da91-46e2-bfe7-579c96269e51
2026-06-14T15:59:01.900+05:30  INFO 33552 --- [food-order-workflow] [ntContainer#0-1] c.f.workflow.delegate.PaymentDelegate    : [PaymentDelegate] Executing payment task for Order ID: ef43c90f-da91-46e2-bfe7-579c96269e51, Amount: 450.0

--- [2026-06-14 15:59:01] PAYMENT PROCESSING (FAILURE PATH SIMULATION) ---
2026-06-14T15:59:01.909+05:30  INFO 25428 --- [payment-service] [nio-8082-exec-9] c.f.payment.service.PaymentService       : [PaymentService] Processing payment for Order ID: ef43c90f-da91-46e2-bfe7-579c96269e51, Amount: 450.0
2026-06-14T15:59:01.914+05:30  INFO 25428 --- [payment-service] [nio-8082-exec-9] c.f.payment.service.PaymentService       : [PaymentService] Saved payment record for Order ID: ef43c90f-da91-46e2-bfe7-579c96269e51 with status: FAILED
2026-06-14T15:59:01.915+05:30  INFO 25428 --- [payment-service] [nio-8082-exec-9] c.f.payment.util.StructuredLogger        : [PaymentService] Order #ef43c90f-da91-46e2-bfe7-579c96269e51 - PAYMENT - FAILURE
2026-06-14T15:59:01.931+05:30  INFO 33552 --- [food-order-workflow] [ntContainer#0-1] c.f.workflow.delegate.PaymentDelegate    : [PaymentDelegate] Received API response status: 'FAILURE' for Order ID: ef43c90f-da91-46e2-bfe7-579c96269e51

--- [2026-06-14 15:59:01] SAGA ROLLBACK / ORDER CANCELLATION ---
2026-06-14T15:59:01.933+05:30  INFO 33552 --- [food-order-workflow] [ntContainer#0-1] c.f.w.d.UpdateOrderStatusDelegate        : [UpdateOrderStatusDelegate] Executing order status update for Order ID: ef43c90f-da91-46e2-bfe7-579c96269e51, paymentSuccess: false
2026-06-14T15:59:01.965+05:30  INFO 33552 --- [food-order-workflow] [ntContainer#0-1] c.f.w.d.UpdateOrderStatusDelegate        : [UpdateOrderStatusDelegate] Successfully updated Order ID: ef43c90f-da91-46e2-bfe7-579c96269e51 to status: CANCELLED
2026-06-14T15:59:02.083+05:30  INFO 33552 --- [food-order-workflow] [ntContainer#0-1] c.f.w.messaging.OrderCreatedListener     : [WorkflowService] Process instance started: dc6f0d09-67db-11f1-ba59-00155d37e503 with Business Key (Order ID): ef43c90f-da91-46e2-bfe7-579c96269e51
```
