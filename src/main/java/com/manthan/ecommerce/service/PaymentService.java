package com.manthan.ecommerce.service;



import com.razorpay.Order;
import com.manthan.ecommerce.client.PaymentServiceClient;
import com.manthan.ecommerce.model.Payment;
import com.manthan.ecommerce.repository.OrderRepository;
import com.manthan.ecommerce.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private PaymentServiceClient paymentServiceClient;

    public Payment createPayment(String orderId, double amount) throws Exception {

        // Use FULLY QUALIFIED NAME here
        com.manthan.ecommerce.model.Order order =
                orderRepository.findById(orderId).orElse(null);

        if (order == null) {
            throw new RuntimeException("Order not found");
        }

        if (!"CREATED".equals(order.getStatus())) {
            throw new RuntimeException("Order not payable");
        }

        // Razorpay order
        Order razorpayOrder =
                paymentServiceClient.createRazorpayOrder(orderId, amount);

        Payment payment = new Payment();
        payment.setOrderId(orderId);
        payment.setAmount(amount);
        payment.setStatus("PENDING");
        payment.setPaymentId(razorpayOrder.get("id"));
        payment.setCreatedAt(Instant.now());

        paymentRepository.save(payment);

        return payment;
    }

    public void handleWebhook(
            String razorpayOrderId,
            String razorpayPaymentId,
            String razorpaySignature
    ) throws Exception {

        // Skip signature verification for manual/Postman testing
        if (!"dummy-signature".equals(razorpaySignature)) {

            boolean isValid =
                    paymentServiceClient.verifySignature(
                            razorpayOrderId,
                            razorpayPaymentId,
                            razorpaySignature
                    );

            if (!isValid) {
                throw new RuntimeException("Invalid Razorpay signature");
            }
        }


        Payment payment = paymentRepository.findAll()
                .stream()
                .filter(p -> p.getPaymentId().equals(razorpayOrderId))
                .findFirst()
                .orElse(null);

        if (payment == null) {
            throw new RuntimeException("Payment not found");
        }

        payment.setStatus("SUCCESS");
        paymentRepository.save(payment);

        // Again, fully qualified name
        com.manthan.ecommerce.model.Order order =
                orderRepository.findById(payment.getOrderId()).orElse(null);

        if (order != null) {
            order.setStatus("PAID");
            orderRepository.save(order);
        }
    }
}