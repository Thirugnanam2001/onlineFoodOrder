package com.foodorder.order.service;

import com.foodorder.order.dto.OrderCreatedEvent;
import com.foodorder.order.dto.OrderRequestDTO;
import com.foodorder.order.dto.OrderResponseDTO;
import com.foodorder.order.model.Order;
import com.foodorder.order.model.OrderStatus;
import com.foodorder.order.messaging.OrderEventProducer;
import com.foodorder.order.repository.OrderRepository;
import com.foodorder.order.util.StructuredLogger;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@SuppressWarnings("null")
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderEventProducer orderEventProducer;

    @Transactional
    public OrderResponseDTO createOrder(OrderRequestDTO request) {
        Order order = Order.builder()
                .id(UUID.randomUUID().toString())
                .customerName(request.getCustomerName())
                .item(request.getItem())
                .amount(request.getAmount())
                .status(OrderStatus.PLACED)
                .build();

        Order savedOrder = orderRepository.save(order);

        OrderCreatedEvent event = OrderCreatedEvent.builder()
                .orderId(savedOrder.getId())
                .customerName(savedOrder.getCustomerName())
                .item(savedOrder.getItem())
                .amount(savedOrder.getAmount())
                .status(savedOrder.getStatus().name())
                .build();
        orderEventProducer.sendOrderCreatedEvent(event);
        StructuredLogger.log("OrderService", savedOrder.getId(), "CREATE", "PLACED");

        return mapToResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public List<OrderResponseDTO> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public OrderResponseDTO getOrderById(String id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));
        return mapToResponse(order);
    }

    @Transactional
    public OrderResponseDTO updateOrderStatus(String id, OrderStatus status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));
        order.setStatus(status);
        Order savedOrder = orderRepository.save(order);
        return mapToResponse(savedOrder);
    }

    private OrderResponseDTO mapToResponse(Order order) {
        return OrderResponseDTO.builder()
                .id(order.getId())
                .customerName(order.getCustomerName())
                .item(order.getItem())
                .amount(order.getAmount())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }
}
