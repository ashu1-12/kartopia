package com.ecommerce.flipkartclone.service;

import com.ecommerce.flipkartclone.dto.*;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;


public interface PaymentService {

    public PaymentOrderResponse createPaymentOrder(Long userId, PaymentOrderRequest request);

    public void verifyPayment(PaymentVerifyRequest request) ;
}