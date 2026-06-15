package com.foodorder.workflow.delegate;

import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.BpmnError;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component("updateOrderStatusDelegate")
@Slf4j
@SuppressWarnings("null")
public class UpdateOrderStatusDelegate implements JavaDelegate {

    private final RestTemplate restTemplate;

    @Value("${order.service.url:http://localhost:8081/api/orders}")
    private String orderServiceUrl;

    public UpdateOrderStatusDelegate() {
        this.restTemplate = new RestTemplate();
    }

    public UpdateOrderStatusDelegate(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public void execute(DelegateExecution execution) throws Exception {
        String orderId = (String) execution.getVariable("orderId");
        Boolean paymentSuccess = (Boolean) execution.getVariable("paymentSuccess");

        log.info("[UpdateOrderStatusDelegate] Executing order status update for Order ID: {}, paymentSuccess: {}", orderId, paymentSuccess);

        if (orderId == null) {
            log.error("[UpdateOrderStatusDelegate] Process variable 'orderId' is missing.");
            throw new BpmnError("ORDER_UPDATE_VALIDATION_ERROR", "Missing orderId process variable.");
        }

        // Determine target status based on workflow execution flow
        // If payment failed (paymentSuccess == false), status = CANCELLED
        // If workflow completed (paymentSuccess == true), status = DELIVERED
        String status = (paymentSuccess != null && paymentSuccess) ? "DELIVERED" : "CANCELLED";

        // Allow overriding the status explicitly via a process variable if needed
        String explicitStatus = (String) execution.getVariable("targetStatus");
        if (explicitStatus != null) {
            status = explicitStatus;
        }

        String url = String.format("%s/%s/status?status=%s", orderServiceUrl, orderId, status);
        
        try {
            restTemplate.put(url, null);
            log.info("[UpdateOrderStatusDelegate] Successfully updated Order ID: {} to status: {}", orderId, status);
        } catch (Exception e) {
            log.error("[UpdateOrderStatusDelegate] Failed to update Order ID: {} status to {}. Error: {}", 
                      orderId, status, e.getMessage());
            // Throw runtime exception to let Camunda automatically trigger transaction rollback and engine retries
            throw new RuntimeException("Order Service is currently unavailable for status update: " + orderId, e);
        }
    }
}
