package com.ecommerce.flipkartclone.mapper;

import com.ecommerce.flipkartclone.dto.OrderItemResponse;
import com.ecommerce.flipkartclone.dto.OrderResponse;
import com.ecommerce.flipkartclone.entity.Order;

import java.util.List;

public class OrderMapper {

    public static OrderResponse mapToResponse(Order order) {
        OrderResponse resp = new OrderResponse();
        resp.setId(order.getId());
        resp.setUserId(order.getUser().getId());
        resp.setTotalAmount(order.getTotalAmount());
        resp.setOrderStatusstatus(order.getStatus());
        resp.setPaymentStatus(order.getPaymentStatus());
        resp.setCreatedAt(order.getCreatedAt());

        List<OrderItemResponse> itemResponses = order.getItems().stream().map(oi -> {
            OrderItemResponse oir = new OrderItemResponse();
            oir.setId(oi.getId());
            oir.setProductId(oi.getProduct().getId());
            oir.setProductName(oi.getProduct().getName());
            oir.setPriceAtPurchase(oi.getPriceAtPurchase());
            oir.setQuantity(oi.getQuantity());
            oir.setLineTotal(oi.getLineTotal());
            return oir;
        }).toList();

        resp.setItems(itemResponses);
        return resp;
    }
}
