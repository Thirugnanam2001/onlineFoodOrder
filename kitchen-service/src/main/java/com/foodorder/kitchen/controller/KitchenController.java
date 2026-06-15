package com.foodorder.kitchen.controller;

import com.foodorder.kitchen.dto.PrepareRequestDTO;
import com.foodorder.kitchen.dto.PrepareResponseDTO;
import com.foodorder.kitchen.service.KitchenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class KitchenController {

    private final KitchenService kitchenService;

    @PostMapping("/kitchen/prepare")
    public ResponseEntity<PrepareResponseDTO> prepareOrder(@RequestBody PrepareRequestDTO request) {
        PrepareResponseDTO response = kitchenService.prepareOrder(request);
        return ResponseEntity.ok(response);
    }
}
