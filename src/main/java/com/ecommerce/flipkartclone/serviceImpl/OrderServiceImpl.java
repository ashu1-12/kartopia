package com.ecommerce.flipkartclone.serviceImpl;

import com.ecommerce.flipkartclone.dto.OrderItemResponse;
import com.ecommerce.flipkartclone.dto.OrderResponse;
import com.ecommerce.flipkartclone.entity.*;
import com.ecommerce.flipkartclone.mapper.OrderMapper;
import com.ecommerce.flipkartclone.repository.CartRepository;
import com.ecommerce.flipkartclone.repository.OrderRepository;
import com.ecommerce.flipkartclone.repository.ProductRepository;
import com.ecommerce.flipkartclone.repository.UserRepository;
import com.ecommerce.flipkartclone.service.OrderService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.ecommerce.flipkartclone.mapper.OrderMapper.mapToResponse;

@Service
public class OrderServiceImpl implements OrderService {

    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    public OrderServiceImpl(UserRepository userRepository,
                            CartRepository cartRepository,
                            ProductRepository productRepository,
                            OrderRepository orderRepository) {
        this.userRepository = userRepository;
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    @Override
    @Transactional
    public OrderResponse placeOrderFromCart(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found " + userId));

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new IllegalArgumentException("Cart not found for user " + userId));

        if (cart.getItems().isEmpty()) {
            throw new IllegalArgumentException("Cart is empty, cannot place order");
        }

        Order order = new Order();
        order.setUser(user);
        order.setStatus(OrderStatus.CREATED);
        order.setPaymentStatus(PaymentStatus.PENDING);

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (CartItem ci : cart.getItems()) {
            Product product = ci.getProduct();

            // optional: stock validation
            if (product.getStockQuantity() < ci.getQuantity()) {
                throw new IllegalArgumentException("Insufficient stock for product id " + product.getId());
            }

            // reduce stock
            product.setStockQuantity(product.getStockQuantity() - ci.getQuantity());
            productRepository.save(product);

            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setProduct(product);
            oi.setQuantity(ci.getQuantity());
            oi.setPriceAtPurchase(product.getPrice());

            BigDecimal lineTotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(ci.getQuantity()));
            oi.setLineTotal(lineTotal);

            total = total.add(lineTotal);
            orderItems.add(oi);
        }

        order.setItems(orderItems);
        order.setTotalAmount(total);

        // save order with items
        Order savedOrder = orderRepository.save(order);

        // clear cart
        cart.getItems().clear();
        cartRepository.save(cart);
        // Replace kafkaTemplate.send line with:
        Map<String, Object> event = Map.of("orderId", savedOrder.getId(), "userId", userId);
        String payload = null;
        try {
            payload = new ObjectMapper().writeValueAsString(event);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        kafkaTemplate.send("order-placed", payload);
        return mapToResponse(savedOrder);
    }

    @Override
    public List<OrderResponse> getOrdersForUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found " + userId));

        return orderRepository.findByUser(user).stream()
                .map(OrderMapper::mapToResponse)
                .toList();
    }

    @Override
    public OrderResponse getOrderById(Long userId, Long orderId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found " + userId));

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found " + orderId));

        if (!order.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Order does not belong to this user");
        }

        return mapToResponse(order);
    }

    @Override
    public void updateStatus(String razorpayOrderId, String status) {
        // Find order by razorpayOrderId or linked field, set status
        // orderRepository.save(order);
    }
}

