package com.ecommerce.flipkartclone.kafka;

import com.ecommerce.flipkartclone.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class KafkaConsumer {

    private final NotificationService notificationService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // Listens to order-placed topic
    // OrderServiceImpl publishes: {"orderId": 1, "userId": 1}
    @KafkaListener(topics = "order-placed", groupId = "notification-group")
    public void handleOrderPlaced(String message) {
        try {
            log.info("Received order-placed event: {}", message);

            // Parse the JSON string back to a Map
            Map<String, Object> event = objectMapper.readValue(message, Map.class);

            Long orderId = Long.valueOf(event.get("orderId").toString());
            Long userId  = Long.valueOf(event.get("userId").toString());

            // Trigger email
            notificationService.sendOrderPlacedEmail(orderId, userId);

        } catch (Exception e) {
            log.error("Error processing order-placed event: {}", e.getMessage());
        }
    }

    // Listens to payment-success topic
    // PaymentServiceImpl publishes: orderId as a string e.g. "2"
    @KafkaListener(topics = "payment-success", groupId = "notification-group")
    public void handlePaymentSuccess(String message) {
        try {
            log.info("Received payment-success event: {}", message);

            // Message is just the orderId as a plain string
            Long orderId = Long.valueOf(message.trim());

            // Trigger email
            notificationService.sendPaymentSuccessEmail(orderId);

        } catch (Exception e) {
            log.error("Error processing payment-success event: {}", e.getMessage());
        }
    }
}
