package com.foodorder.workflow.messaging;

import com.foodorder.workflow.config.JmsConfig;
import com.foodorder.workflow.dto.OrderCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.RuntimeService;
import org.camunda.bpm.engine.runtime.ProcessInstance;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderCreatedListener {

    private final RuntimeService runtimeService;

    @JmsListener(destination = JmsConfig.ORDER_CREATED_QUEUE)
    public void onOrderCreated(OrderCreatedEvent event) {
        log.info("[WorkflowService] Message consumed from queue '{}' for Order ID: {}", 
                 JmsConfig.ORDER_CREATED_QUEUE, event.getOrderId());
        
        try {
            // Define process variables to pass into Camunda
            Map<String, Object> variables = new HashMap<>();
            variables.put("orderId", event.getOrderId());
            variables.put("customerName", event.getCustomerName());
            variables.put("item", event.getItem());
            if (event.getAmount() != null) {
                variables.put("amount", event.getAmount().doubleValue());
            }
            
            // Set initial routing condition for exclusive gateway
            variables.put("paymentSuccess", false); 

            // Start the process instance in Camunda using the Order ID as Business Key
            ProcessInstance processInstance = runtimeService.startProcessInstanceByKey(
                    "order-processing", 
                    event.getOrderId(), 
                    variables
            );

            log.info("[WorkflowService] Process instance started: {} with Business Key (Order ID): {}", 
                     processInstance.getId(), event.getOrderId());

        } catch (Exception e) {
            log.error("[WorkflowService] Failed to start Camunda workflow for Order ID {}: {}", 
                      event.getOrderId(), e.getMessage(), e);
            // Re-throw to allow transaction rollbacks and trigger error-handler
            throw new RuntimeException("Error starting process instance for order: " + event.getOrderId(), e);
        }
    }
}
