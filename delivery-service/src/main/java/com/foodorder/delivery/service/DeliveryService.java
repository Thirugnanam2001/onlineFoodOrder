package com.foodorder.delivery.service;

import com.foodorder.delivery.dto.DeliveryRequestDTO;
import com.foodorder.delivery.dto.DeliveryResponseDTO;
import com.foodorder.delivery.model.Delivery;
import com.foodorder.delivery.model.DeliveryStatus;
import com.foodorder.delivery.repository.DeliveryRepository;
import com.foodorder.delivery.util.StructuredLogger;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@SuppressWarnings("null")
public class DeliveryService {

    private final DeliveryRepository deliveryRepository;

    @Transactional
    public DeliveryResponseDTO startDelivery(DeliveryRequestDTO request) {
        log.info("[DeliveryService] Starting delivery process for Order ID: {}", request.getOrderId());

        // Assign a mock driver
        String mockDriverId = "driver-" + UUID.randomUUID().toString().substring(0, 8);
        String address = request.getDeliveryAddress() != null ? request.getDeliveryAddress() : "123 Mock Street";

        // Create and save delivery record directly marking it as DELIVERED
        Delivery delivery = Delivery.builder()
                .id(UUID.randomUUID().toString())
                .orderId(request.getOrderId())
                .driverId(mockDriverId)
                .deliveryAddress(address)
                .status(DeliveryStatus.DELIVERED)
                .dispatchedAt(LocalDateTime.now())
                .deliveredAt(LocalDateTime.now())
                .build();

        Delivery savedDelivery = deliveryRepository.save(delivery);
        log.info("[DeliveryService] Delivery complete. Assigned driver {} to Order ID {}, delivery record: {}", 
                 mockDriverId, request.getOrderId(), savedDelivery.getId());
        StructuredLogger.log("DeliveryService", request.getOrderId(), "DELIVERY", "DELIVERED");

        return DeliveryResponseDTO.builder()
                .id(savedDelivery.getId())
                .orderId(savedDelivery.getOrderId())
                .driverId(savedDelivery.getDriverId())
                .status(savedDelivery.getStatus().name()) // Returns DELIVERED
                .build();
    }
}
