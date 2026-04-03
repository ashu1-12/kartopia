package com.ecommerce.flipkartclone.serviceImpl;

import com.ecommerce.flipkartclone.entity.Order;
import com.ecommerce.flipkartclone.entity.User;
import com.ecommerce.flipkartclone.repository.OrderRepository;
import com.ecommerce.flipkartclone.repository.UserRepository;
import com.ecommerce.flipkartclone.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationServiceImpl implements NotificationService {

    private final JavaMailSender mailSender;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    @Override
    public void sendOrderPlacedEmail(Long orderId, Long userId) {
        try {
            // 1. Fetch order and user from DB
            Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));

            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found: " + userId));

            // 2. Build the email
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setTo(user.getEmail());
            mail.setSubject("✅ Order Placed — Order #" + orderId);
            mail.setText(
                    "Hi " + user.getName() + ",\n\n" +
                            "Your order has been placed successfully!\n\n" +
                            "Order ID   : #" + orderId + "\n" +
                            "Amount     : ₹" + order.getTotalAmount() + "\n" +
                            "Status     : " + order.getStatus() + "\n\n" +
                            "Please complete your payment to confirm the order.\n\n" +
                            "Thanks,\n" +
                            "Flipkart Clone Team"
            );

            // 3. Send it
            mailSender.send(mail);
            log.info("Order placed email sent to {}", user.getEmail());

        } catch (Exception e) {
            // Never let email failure crash the app
            log.error("Failed to send order placed email for orderId {}: {}", orderId, e.getMessage());
        }
    }

    @Override
    public void sendPaymentSuccessEmail(Long orderId) {
        try {
            // 1. Fetch order and user
            Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));

            User user = order.getUser();

            // 2. Build the email
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setTo(user.getEmail());
            mail.setSubject("💰 Payment Confirmed — Order #" + orderId);
            mail.setText(
                    "Hi " + user.getName() + ",\n\n" +
                            "Great news! Your payment has been confirmed.\n\n" +
                            "Order ID       : #" + orderId + "\n" +
                            "Amount Paid    : ₹" + order.getTotalAmount() + "\n" +
                            "Payment Status : " + order.getPaymentStatus() + "\n" +
                            "Razorpay ID    : " + order.getRazorpayOrderId() + "\n\n" +
                            "Your order is now being processed and will be shipped soon.\n\n" +
                            "Thanks,\n" +
                            "Flipkart Clone Team"
            );

            // 3. Send it
            mailSender.send(mail);
            log.info("Payment success email sent to {}", user.getEmail());

        } catch (Exception e) {
            log.error("Failed to send payment success email for orderId {}: {}", orderId, e.getMessage());
        }
    }
}
