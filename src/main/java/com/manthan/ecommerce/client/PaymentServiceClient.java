package com.manthan.ecommerce.client;


import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.Utils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PaymentServiceClient {

    @Autowired
    private RazorpayClient razorpayClient;

    @Value("${razorpay.key.secret}")
    private String keySecret;

    /**
     * Create Razorpay Order
     */
    public Order createRazorpayOrder(String receiptId, double amount) throws Exception {

        JSONObject request = new JSONObject();
        request.put("amount", (int) (amount * 100)); // INR → paise
        request.put("currency", "INR");
        request.put("receipt", receiptId);

        return razorpayClient.orders.create(request);
    }

    /**
     * Verify Razorpay signature
     */
    public boolean verifySignature(
            String razorpayOrderId,
            String razorpayPaymentId,
            String razorpaySignature
    ) throws Exception {

        String payload = razorpayOrderId + "|" + razorpayPaymentId;
        return Utils.verifySignature(payload, razorpaySignature, keySecret);
    }
}