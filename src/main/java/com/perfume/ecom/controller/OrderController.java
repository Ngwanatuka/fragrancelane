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
    private final com.perfume.ecom.service.CourierGuyService courierGuyService;

    @GetMapping("/shipping-rate")
    public org.springframework.http.ResponseEntity<?> getShippingRate(
            @RequestParam(required = false, defaultValue = "") String city,
            @RequestParam(required = false, defaultValue = "") String state,
            @RequestParam(required = false, defaultValue = "") String address,
            @RequestParam(required = false, defaultValue = "0") java.math.BigDecimal subtotal) {
        
        java.math.BigDecimal shippingCost = java.math.BigDecimal.valueOf(50);
        
        if (city.toLowerCase().contains("johannesburg") || 
            state.toLowerCase().contains("johannesburg") ||
            address.toLowerCase().contains("johannesburg") ||
            subtotal.compareTo(java.math.BigDecimal.valueOf(1200)) >= 0) {
            shippingCost = java.math.BigDecimal.ZERO;
        } else {
            java.math.BigDecimal apiRate = courierGuyService.getShippingRate(city, state, address);
            if (apiRate != null) {
                shippingCost = apiRate;
            }
        }
        
        return org.springframework.http.ResponseEntity.ok(java.util.Collections.singletonMap("rate", shippingCost));
    }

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

    @GetMapping("/{userId}")
    public List<Order> getUserOrders(@PathVariable Long userId) {
        return orderService.getUserOrders(userId);
    }
}
