package com.foodorder.payment.service;

import com.foodorder.payment.dto.PaymentRequestDTO;
import com.foodorder.payment.dto.PaymentResponseDTO;
import com.foodorder.payment.model.Payment;
import com.foodorder.payment.model.PaymentStatus;
import com.foodorder.payment.repository.PaymentRepository;
import com.foodorder.payment.util.StructuredLogger;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Random;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@SuppressWarnings("null")
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final Random random = new Random();

    @Transactional
    public PaymentResponseDTO processPayment(PaymentRequestDTO request) {
        log.info("[PaymentService] Processing payment for Order ID: {}, Amount: {}", request.getOrderId(), request.getAmount());

        // 70% success, 30% failure simulation
        boolean isSuccess = random.nextInt(100) < 70;
        PaymentStatus status = isSuccess ? PaymentStatus.COMPLETED : PaymentStatus.FAILED;

        Payment payment = Payment.builder()
                .id(UUID.randomUUID().toString())
                .orderId(request.getOrderId())
                .amount(request.getAmount())
                .status(status)
                .paymentMethod("CREDIT_CARD") // Mock payment gateway default
                .transactionId(UUID.randomUUID().toString())
                .build();

        paymentRepository.save(payment);
        log.info("[PaymentService] Saved payment record for Order ID: {} with status: {}", request.getOrderId(), status);
        StructuredLogger.log("PaymentService", request.getOrderId(), "PAYMENT", isSuccess ? "SUCCESS" : "FAILURE");

        return PaymentResponseDTO.builder()
                .status(isSuccess ? "SUCCESS" : "FAILURE")
                .build();
    }
}
