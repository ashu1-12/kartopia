package com.ecommerce.flipkartclone.controller;

import com.ecommerce.flipkartclone.dto.OrderResponse;
import com.ecommerce.flipkartclone.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users/{userId}/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // checkout: create order from current cart
    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(@PathVariable Long userId) {
        return ResponseEntity.ok(orderService.placeOrderFromCart(userId));
    }

    // list orders for user
    @GetMapping
    public ResponseEntity<List<OrderResponse>> getOrders(@PathVariable Long userId) {
        return ResponseEntity.ok(orderService.getOrdersForUser(userId));
    }

    // get single order
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable Long userId,
                                                  @PathVariable Long orderId) {
        return ResponseEntity.ok(orderService.getOrderById(userId, orderId));
    }
}