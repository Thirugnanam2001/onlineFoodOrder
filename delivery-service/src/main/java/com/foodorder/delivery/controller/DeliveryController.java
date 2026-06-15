package com.foodorder.delivery.controller;

import com.foodorder.delivery.dto.DeliveryRequestDTO;
import com.foodorder.delivery.dto.DeliveryResponseDTO;
import com.foodorder.delivery.service.DeliveryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class DeliveryController {

    private final DeliveryService deliveryService;

    @PostMapping("/delivery/start")
    public ResponseEntity<DeliveryResponseDTO> startDelivery(@RequestBody DeliveryRequestDTO request) {
        DeliveryResponseDTO response = deliveryService.startDelivery(request);
        return ResponseEntity.ok(response);
    }
}
