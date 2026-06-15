package com.foodorder.order.config;

import jakarta.jms.Queue;
import org.apache.activemq.command.ActiveMQQueue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.support.converter.MappingJackson2MessageConverter;
import org.springframework.jms.support.converter.MessageConverter;
import org.springframework.jms.support.converter.MessageType;

@Configuration
public class JmsConfig {

    public static final String ORDER_CREATED_QUEUE = "order.created";

    @Bean
    public Queue orderCreatedQueue() {
        return new ActiveMQQueue(ORDER_CREATED_QUEUE);
    }

    @Bean
    public MessageConverter jacksonJmsMessageConverter() {
        MappingJackson2MessageConverter converter = new MappingJackson2MessageConverter();
        converter.setTargetType(MessageType.TEXT);
        converter.setTypeIdPropertyName("_type");
        
        java.util.Map<String, Class<?>> typeIdMappings = new java.util.HashMap<>();
        typeIdMappings.put("OrderCreatedEvent", com.foodorder.order.dto.OrderCreatedEvent.class);
        converter.setTypeIdMappings(typeIdMappings);
        
        return converter;
    }
}
