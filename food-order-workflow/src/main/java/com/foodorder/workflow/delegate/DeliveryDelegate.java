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

@Component("deliveryDelegate")
@Slf4j
@SuppressWarnings("null")
public class DeliveryDelegate implements JavaDelegate {

    private final RestTemplate restTemplate;

    @Value("${delivery.service.url:http://localhost:8084/delivery/start}")
    private String deliveryServiceUrl;

    @Value("${order.service.url:http://localhost:8081/api/orders}")
    private String orderServiceUrl;

    public DeliveryDelegate() {
        this.restTemplate = new RestTemplate();
    }

    public DeliveryDelegate(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public void execute(DelegateExecution execution) throws Exception {
        String orderId = (String) execution.getVariable("orderId");
        
        log.info("[DeliveryDelegate] Invoking Delivery Service for Order ID: {}", orderId);

        if (orderId == null) {
            log.error("[DeliveryDelegate] Process variable 'orderId' is missing.");
            throw new BpmnError("DELIVERY_VALIDATION_ERROR", "Missing orderId process variable.");
        }

        // Map request payload
        Map<String, Object> request = new HashMap<>();
        request.put("orderId", orderId);
        request.put("deliveryAddress", "123 Main Street"); // Mock address

        try {
            // 1. Call Delivery Service API
            @SuppressWarnings("rawtypes")
            ResponseEntity<Map> response = restTemplate.postForEntity(deliveryServiceUrl, request, Map.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                @SuppressWarnings("unchecked")
                Map<String, Object> body = response.getBody();
                if (body != null) {
                    String status = (String) body.get("status");
                    String deliveryId = (String) body.get("id");
                    
                    log.info("[DeliveryDelegate] Delivery status for Order {}: {}, Delivery ID: {}", 
                             orderId, status, deliveryId);
                    
                    execution.setVariable("deliveryId", deliveryId);
                    execution.setVariable("deliveryStatus", status);

                    // 2. Call Order Service to update status to DELIVERED
                    String updateUrl = String.format("%s/%s/status?status=DELIVERED", orderServiceUrl, orderId);
                    restTemplate.put(updateUrl, null);
                    log.info("[DeliveryDelegate] Order status updated to DELIVERED for Order ID: {}", orderId);
                } else {
                    log.error("[DeliveryDelegate] Delivery Service returned empty body for Order: {}", orderId);
                    throw new BpmnError("DELIVERY_API_ERROR", "Delivery Service returned empty body");
                }
            } else {
                log.error("[DeliveryDelegate] Delivery Service returned error status: {} for Order: {}", 
                          response.getStatusCode(), orderId);
                throw new BpmnError("DELIVERY_API_ERROR", "Delivery Service returned error code: " + response.getStatusCode());
            }
        } catch (RestClientException e) {
            log.error("[DeliveryDelegate] Network exception invoking Delivery Service for Order ID: {}. Error: {}", 
                      orderId, e.getMessage());
            throw new RuntimeException("Delivery Service is currently unavailable for order: " + orderId, e);
        }
    }
}
