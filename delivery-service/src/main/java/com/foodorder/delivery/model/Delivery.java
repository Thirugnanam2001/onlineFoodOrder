package com.foodorder.delivery.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "deliveries")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Delivery {

    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "order_id", length = 36, nullable = false, unique = true)
    private String orderId;

    @Column(name = "driver_id", length = 36)
    private String driverId;

    @Column(name = "delivery_address", length = 500, nullable = false)
    private String deliveryAddress;

    @Enumerated(EnumType.STRING)
    @Column(length = 32, nullable = false)
    private DeliveryStatus status;

    @Column(name = "dispatched_at")
    private LocalDateTime dispatchedAt;

    @Column(name = "delivered_at")
    private LocalDateTime deliveredAt;
}
