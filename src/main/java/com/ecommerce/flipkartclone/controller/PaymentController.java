package com.ecommerce.flipkartclone.controller;

import com.ecommerce.flipkartclone.dto.PaymentOrderRequest;
import com.ecommerce.flipkartclone.dto.PaymentOrderResponse;
import com.ecommerce.flipkartclone.dto.PaymentVerifyRequest;
import com.ecommerce.flipkartclone.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/order/{userId}")
    public ResponseEntity<PaymentOrderResponse> createOrder(@Valid @PathVariable Long userId,@Valid @RequestBody PaymentOrderRequest request) {
        return ResponseEntity.ok(paymentService.createPaymentOrder(userId,request));
    }

    @PostMapping("/verify")
    public ResponseEntity<Void> verifyPayment(@Valid @RequestBody PaymentVerifyRequest request) {
        paymentService.verifyPayment(request);
        return ResponseEntity.ok().build();
    }
}
