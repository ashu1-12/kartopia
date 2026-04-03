package com.ecommerce.flipkartclone.dto;

import com.ecommerce.flipkartclone.entity.OrderItem;

import java.util.List;

public record OrderPlacedEvent(
        Long orderId,
        Long userId,
        Double totalAmount,
        List<OrderItem> items
){}
