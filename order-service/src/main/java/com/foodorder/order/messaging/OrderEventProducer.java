package com.foodorder.order.messaging;

import com.foodorder.order.config.JmsConfig;
import com.foodorder.order.dto.OrderCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
@SuppressWarnings("null")
public class OrderEventProducer {

    private final JmsTemplate jmsTemplate;

    public void sendOrderCreatedEvent(OrderCreatedEvent event) {
        jmsTemplate.convertAndSend(JmsConfig.ORDER_CREATED_QUEUE, event);
        log.info("[OrderService] Order #{} - Event Published", event.getOrderId());
    }
}
