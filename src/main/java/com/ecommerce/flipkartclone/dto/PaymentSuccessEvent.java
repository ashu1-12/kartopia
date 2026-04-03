package com.ecommerce.flipkartclone.dto;

// PaymentSuccessEvent.java
public record PaymentSuccessEvent(Long orderId, String paymentId, String status) {}
