package com.manthan.ecommerce.service;

import com.manthan.ecommerce.model.CartItem;
import com.manthan.ecommerce.model.Order;
import com.manthan.ecommerce.repository.CartRepository;
import com.manthan.ecommerce.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class OrderService {

    @Autowired
    private  OrderRepository orderRepository;
    @Autowired
    private  CartRepository cartRepository;


    public Order createOrder(String userId) {
        List<CartItem> cartItems = cartRepository.findByUserId(userId);

        double totalAmount = cartItems.stream()
                .mapToDouble(item -> item.getQuantity() * 100)
                .sum();

        Order order = new Order();
        order.setUserId(userId);
        order.setTotalAmount(totalAmount);
        order.setStatus("CREATED");
        order.setCreatedAt(Instant.now());

        Order savedOrder = orderRepository.save(order);

        cartRepository.deleteByUserId(userId);

        return savedOrder;
    }

    public Order getOrderById(String orderId) {
        return orderRepository.findById(orderId).orElse(null);

    }


    public List<Order> getOrdersByUser(String userId) {
        return orderRepository.findByUserId(userId);
    }

    public Order cancelOrder(String orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if ("PAID".equals(order.getStatus())) {
            throw new RuntimeException("Paid orders cannot be cancelled");
        }

        order.setStatus("CANCELLED");
        return orderRepository.save(order);
    }

}