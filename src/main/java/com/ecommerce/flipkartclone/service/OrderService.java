package com.ecommerce.flipkartclone.service;

import com.ecommerce.flipkartclone.dto.OrderResponse;

import java.util.List;

public interface OrderService {

    OrderResponse placeOrderFromCart(Long userId);

    List<OrderResponse> getOrdersForUser(Long userId);

    OrderResponse getOrderById(Long userId, Long orderId);

    void updateStatus(String razorpayOrderId, String status) ;
}
