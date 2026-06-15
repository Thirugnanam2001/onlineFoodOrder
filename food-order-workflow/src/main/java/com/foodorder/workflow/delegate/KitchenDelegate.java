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

@Component("kitchenDelegate")
@Slf4j
@SuppressWarnings("null")
public class KitchenDelegate implements JavaDelegate {

    private final RestTemplate restTemplate;

    @Value("${kitchen.service.url:http://localhost:8083/kitchen/prepare}")
    private String kitchenServiceUrl;

    public KitchenDelegate() {
        this.restTemplate = new RestTemplate();
    }

    public KitchenDelegate(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public void execute(DelegateExecution execution) throws Exception {
        String orderId = (String) execution.getVariable("orderId");

        log.info("[KitchenDelegate] Invoking Kitchen Service to prepare Order ID: {}", orderId);

        if (orderId == null) {
            log.error("[KitchenDelegate] Process variable 'orderId' is missing.");
            throw new BpmnError("KITCHEN_VALIDATION_ERROR", "Missing orderId process variable.");
        }

        // Map request payload
        Map<String, Object> request = new HashMap<>();
        request.put("orderId", orderId);

        try {
            @SuppressWarnings("rawtypes")
            ResponseEntity<Map> response = restTemplate.postForEntity(kitchenServiceUrl, request, Map.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                @SuppressWarnings("unchecked")
                Map<String, Object> body = response.getBody();
                if (body != null) {
                    String status = (String) body.get("status");
                    String ticketId = (String) body.get("ticketId");
                    
                    log.info("[KitchenDelegate] Kitchen ticket generated: {} with status: {} for Order: {}", 
                             ticketId, status, orderId);
                    
                    // Save outcomes back to Camunda process context
                    execution.setVariable("kitchenTicketId", ticketId);
                    execution.setVariable("kitchenStatus", status);
                } else {
                    log.error("[KitchenDelegate] Kitchen Service returned empty body for Order ID: {}", orderId);
                    throw new BpmnError("KITCHEN_API_ERROR", "Kitchen Service returned empty body");
                }
            } else {
                log.error("[KitchenDelegate] Kitchen Service responded with error status: {} for Order ID: {}", 
                          response.getStatusCode(), orderId);
                throw new BpmnError("KITCHEN_API_ERROR", "Kitchen Service responded with error status: " + response.getStatusCode());
            }
        } catch (RestClientException e) {
            log.error("[KitchenDelegate] Connection exception calling Kitchen Service for Order ID: {}. Message: {}", 
                      orderId, e.getMessage());
            // Throw runtime exception to let Camunda automatically trigger transaction rollback and engine retries
            throw new RuntimeException("Kitchen Service is currently unavailable for order: " + orderId, e);
        }
    }
}
