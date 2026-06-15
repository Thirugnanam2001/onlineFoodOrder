package com.foodorder.workflow.delegate;

import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.BpmnError;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Component("paymentDelegate")
@Slf4j
@SuppressWarnings("null")
public class PaymentDelegate implements JavaDelegate {

    private final RestTemplate restTemplate;

    @Value("${payment.service.url:http://localhost:8082/payments/process}")
    private String paymentServiceUrl;

    public PaymentDelegate() {
        this.restTemplate = new RestTemplate();
    }

    public PaymentDelegate(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public void execute(DelegateExecution execution) throws Exception {
        String orderId = (String) execution.getVariable("orderId");
        Double amount = (Double) execution.getVariable("amount");

        log.info("[PaymentDelegate] Executing payment task for Order ID: {}, Amount: {}", orderId, amount);

        if (orderId == null || amount == null) {
            log.error("[PaymentDelegate] Validation failed. Process variables 'orderId' or 'amount' are missing.");
            throw new BpmnError("PAYMENT_VALIDATION_ERROR", "Missing orderId or amount process variables.");
        }

        // Map request body fields
        Map<String, Object> request = new HashMap<>();
        request.put("orderId", orderId);
        request.put("amount", amount);

        try {
            @SuppressWarnings("rawtypes")
            ResponseEntity<Map> response = restTemplate.postForEntity(paymentServiceUrl, request, Map.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                @SuppressWarnings("unchecked")
                Map<String, Object> body = response.getBody();
                if (body != null) {
                    String status = (String) body.get("status");
                    
                    log.info("[PaymentDelegate] Received API response status: '{}' for Order ID: {}", status, orderId);
                    
                    // Store payment status outcome
                    execution.setVariable("paymentStatus", status);
                    
                    // Set the routing condition for the BPMN gateway
                    if ("COMPLETED".equalsIgnoreCase(status) || "SUCCESS".equalsIgnoreCase(status)) {
                        execution.setVariable("paymentSuccess", true);
                    } else {
                        execution.setVariable("paymentSuccess", false);
                    }
                } else {
                    log.warn("[PaymentDelegate] Payment Service responded with empty body for Order ID: {}", orderId);
                    execution.setVariable("paymentSuccess", false);
                    execution.setVariable("paymentStatus", "EMPTY_RESPONSE");
                }
            } else {
                log.warn("[PaymentDelegate] Payment Service responded with error code: {} for Order ID: {}", 
                         response.getStatusCode(), orderId);
                
                execution.setVariable("paymentSuccess", false);
                execution.setVariable("paymentStatus", "FAILED_RESPONSE");
            }
        } catch (RestClientException e) {
            log.error("[PaymentDelegate] Network failure calling Payment Service for Order ID: {}. Message: {}", 
                      orderId, e.getMessage());
            
            // Graceful degradation: Mark transaction as failed to route workflow to the cancellation path
            execution.setVariable("paymentSuccess", false);
            execution.setVariable("paymentStatus", "SERVICE_UNAVAILABLE");
        }
    }
}
