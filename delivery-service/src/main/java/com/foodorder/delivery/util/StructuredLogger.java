package com.foodorder.delivery.util;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class StructuredLogger {
    public static void log(String serviceName, String orderId, String action, String result) {
        log.info("[{}] Order #{} - {} - {}", serviceName, orderId, action, result);
    }
}
