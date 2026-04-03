package com.ecommerce.flipkartclone.serviceImpl;

import com.ecommerce.flipkartclone.dto.PaymentOrderRequest;
import com.ecommerce.flipkartclone.dto.PaymentOrderResponse;
import com.ecommerce.flipkartclone.dto.PaymentVerifyRequest;
import com.ecommerce.flipkartclone.entity.Order;
import com.ecommerce.flipkartclone.entity.PaymentStatus;
import com.ecommerce.flipkartclone.repository.OrderRepository;
import com.ecommerce.flipkartclone.service.OrderService;
import com.ecommerce.flipkartclone.service.PaymentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.razorpay.RazorpayClient;

import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import org.json.JSONObject;  // ← REQUIRED IMPORT


@Service
public class PaymentServiceImpl implements PaymentService {  // Remove @RequiredArgsConstructor for simplicity

    @Value("${razorpay.key.id}")
    private String keyId;

    @Value("${razorpay.key.secret}")
    private String keySecret;

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final OrderService orderService;  // Inject to update status
    private final OrderRepository orderRepository;

    public PaymentServiceImpl(KafkaTemplate<String, String> kafkaTemplate, OrderService orderService, OrderRepository orderRepository) {
        this.kafkaTemplate = kafkaTemplate;
        this.orderService = orderService;
        this.orderRepository = orderRepository;
    }

    /*@Override
    public PaymentOrderResponse createPaymentOrder(PaymentOrderRequest request) {
        try {
            // 1. Find YOUR App Order
            Order appOrder = orderRepository.findById(request.orderId())
                    .orElseThrow(() -> new RuntimeException("Order not found"));

            RazorpayClient client = new RazorpayClient(keyId, keySecret);

            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", (long)(request.amount() * 100));
            orderRequest.put("currency", "INR");
            orderRequest.put("receipt", "receipt#" + appOrder.getId());

            JSONObject notes = new JSONObject();
            notes.put("appOrderId", appOrder.getId());
            orderRequest.put("notes", notes);

            // 2. Create Razorpay Order
            com.razorpay.Order razorpayOrder = client.orders.create(orderRequest);
            String razorpayOrderId = razorpayOrder.get("id").toString();

            // 3. ✅ SAVE RAZORPAY ID TO YOUR APP ORDER
            appOrder.setRazorpayOrderId(razorpayOrderId);
            orderRepository.save(appOrder);

            return new PaymentOrderResponse(razorpayOrderId, keyId);

        } catch (RazorpayException e) {
            throw new RuntimeException("Razorpay failed", e);
        }
    }

    @Override
    public void verifyPayment(PaymentVerifyRequest request) {
        try {
            // ✅ OFFICIAL RAZORPAY FORMAT - JSONObject
            JSONObject attributes = new JSONObject();
            attributes.put("razorpay_order_id", request.razorpayOrderId());
            attributes.put("razorpay_payment_id", request.razorpayPaymentId());
            attributes.put("razorpay_signature", request.razorpaySignature());

            // ✅ OFFICIAL METHOD - Expects JSONObject
            boolean isValidSignature = Utils.verifyPaymentSignature(attributes, keySecret);

            if (isValidSignature) {
                Order order = orderRepository.findByRazorpayOrderId(request.razorpayOrderId());
                order.setPaymentStatus(PaymentStatus.PAID);
                orderRepository.save(order);

                String payload = objectMapper.writeValueAsString(order.getId());
                kafkaTemplate.send("payment-success", payload);
            }else {
                throw new RuntimeException("Invalid payment signature — payment rejected");
            }
        } catch (Exception e) {
            throw new RuntimeException("Payment verification failed", e);
        }
    }

    private Long extractOrderIdFromRazorpayOrderId(String razorpayOrderId) {
        // Assuming razorpayOrderId like "order_RC123", parse your orderId
        return Long.parseLong(razorpayOrderId.split("_")[1]);
    }*/
    @Override
    public PaymentOrderResponse createPaymentOrder(Long userID,PaymentOrderRequest request) {
        Order appOrder = orderRepository.findById(request.orderId())
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // MOCK — skip real Razorpay call
        String fakeRazorpayOrderId = "order_TEST_" + request.orderId();
        appOrder.setRazorpayOrderId(fakeRazorpayOrderId);
        orderRepository.save(appOrder);

        return new PaymentOrderResponse(fakeRazorpayOrderId, keyId);
    }

    @Override
    public void verifyPayment(PaymentVerifyRequest request) {
        // MOCK — skip real signature verification
        Order order = orderRepository.findByRazorpayOrderId(request.razorpayOrderId());
        order.setPaymentStatus(PaymentStatus.PAID);
        orderRepository.save(order);

        try {
            String payload = objectMapper.writeValueAsString(order.getId());
            kafkaTemplate.send("payment-success", payload);
        } catch (Exception e) {
            throw new RuntimeException("Kafka send failed", e);
        }
    }
}
