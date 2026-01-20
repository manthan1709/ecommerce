package com.manthan.ecommerce.controller;



import com.manthan.ecommerce.dto.PaymentRequest;
import com.manthan.ecommerce.model.Payment;
import com.manthan.ecommerce.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/create")
    public Map<String, Object> createPayment(@RequestBody PaymentRequest request) throws Exception {

        Payment payment =
                paymentService.createPayment(request.getOrderId(), request.getAmount());

        Map<String, Object> response = new HashMap<>();
        response.put("paymentId", payment.getPaymentId());
        response.put("orderId", payment.getOrderId());
        response.put("amount", payment.getAmount());
        response.put("status", payment.getStatus());
        response.put("razorpayOrderId", payment.getPaymentId());

        return response;
    }
}