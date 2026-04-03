package com.ecommerce.flipkartclone.service;

public interface NotificationService {

    void sendOrderPlacedEmail(Long orderId, Long userId);

    void sendPaymentSuccessEmail(Long orderId);
}