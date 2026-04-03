package com.ecommerce.flipkartclone.dto;

// PaymentOrderResponse.java
public record PaymentOrderResponse(
        String razorpayOrderId,
        String keyId
) {}
