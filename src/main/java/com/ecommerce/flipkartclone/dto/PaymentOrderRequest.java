package com.ecommerce.flipkartclone.dto;


import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record PaymentOrderRequest(
        @NotNull Long orderId,
        @Min(1) Double amount  // in INR, e.g. 599.0
) {}


