package com.foodorder.workflow.config;

import lombok.extern.slf4j.Slf4j;
import org.apache.activemq.broker.BrokerService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class EmbeddedActiveMQConfig {

    @Bean(initMethod = "start", destroyMethod = "stop")
    public BrokerService brokerService() throws Exception {
        log.info("[ActiveMQ] Starting embedded TCP ActiveMQ Broker on tcp://0.0.0.0:61616...");
        BrokerService broker = new BrokerService();
        broker.addConnector("tcp://0.0.0.0:61616");
        broker.setPersistent(false);
        broker.setUseJmx(false);
        broker.setAdvisorySupport(false);
        log.info("[ActiveMQ] Embedded ActiveMQ Broker initialized successfully.");
        return broker;
    }
}
