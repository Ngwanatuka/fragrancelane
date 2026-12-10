package com.perfume.ecom.controller;

import com.perfume.ecom.entity.Order;
import com.perfume.ecom.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final com.perfume.ecom.service.EmailService emailService;

    @PostMapping("/checkout/{userId}")
    public Order checkout(@PathVariable Long userId,
            @RequestBody(required = false) com.perfume.ecom.payload.CreateOrderRequest request) {
        Order order = orderService.placeOrder(userId, request);
        try {
            emailService.sendOrderConfirmation(order.getUser().getEmail(), order);
        } catch (Exception e) {
            // Log error but don't fail the request
            System.err.println("Failed to send email: " + e.getMessage());
        }
        return order;
    }

    @PostMapping("/create-from-cart/{userId}")
    public Order createFromCart(@PathVariable Long userId,
            @RequestBody(required = false) com.perfume.ecom.payload.CreateOrderRequest request) {
        // This is the same as checkout, just a different endpoint name
        return orderService.placeOrder(userId, request);
    }

    @PostMapping("/guest-checkout")
    public Order guestCheckout(@RequestBody com.perfume.ecom.payload.CreateOrderRequest request) {
        return orderService.placeGuestOrder(request);
    }

    @GetMapping("/{userId}")
    public List<Order> getUserOrders(@PathVariable Long userId) {
        return orderService.getUserOrders(userId);
    }
}
