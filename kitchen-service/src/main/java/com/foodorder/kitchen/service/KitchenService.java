package com.foodorder.kitchen.service;

import com.foodorder.kitchen.dto.PrepareRequestDTO;
import com.foodorder.kitchen.dto.PrepareResponseDTO;
import com.foodorder.kitchen.model.KitchenTicket;
import com.foodorder.kitchen.model.TicketStatus;
import com.foodorder.kitchen.repository.KitchenTicketRepository;
import com.foodorder.kitchen.util.StructuredLogger;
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
public class KitchenService {

    private final KitchenTicketRepository kitchenTicketRepository;

    @Transactional
    public PrepareResponseDTO prepareOrder(PrepareRequestDTO request) {
        log.info("[KitchenService] Initiating food preparation for Order ID: {}", request.getOrderId());

        // Create a new Kitchen Ticket with status READY
        KitchenTicket ticket = KitchenTicket.builder()
                .id(UUID.randomUUID().toString())
                .orderId(request.getOrderId())
                .status(TicketStatus.READY)
                .completedAt(LocalDateTime.now()) // Since it immediately returns READY status
                .build();

        KitchenTicket savedTicket = kitchenTicketRepository.save(ticket);
        log.info("[KitchenService] Saved kitchen ticket ID: {} for Order ID: {} with status: {}", 
                 savedTicket.getId(), request.getOrderId(), savedTicket.getStatus());
        StructuredLogger.log("KitchenService", request.getOrderId(), "PREPARATION", "READY");

        return PrepareResponseDTO.builder()
                .ticketId(savedTicket.getId())
                .orderId(savedTicket.getOrderId())
                .status(savedTicket.getStatus().name()) // Returns READY
                .build();
    }
}
