package com.perfume.ecom.service;

import com.perfume.ecom.entity.Order;
import com.perfume.ecom.repository.OrderRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final EmailService emailService;

    @Value("${yoco.public.key}")
    private String yocoPublicKey;

    @Value("${yoco.secret.key}")
    private String yocoSecretKey;

    public OrderRepository getOrderRepository() {
        return orderRepository;
    }

    // Yoco methods
    @Value("${app.frontend.url}")
    private String appFrontendUrl;

    public String getYocoPublicKey() {
        return yocoPublicKey;
    }

    public Map<String, String> initiateCheckout(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (yocoSecretKey == null || yocoSecretKey.isEmpty()) {
            throw new RuntimeException("Yoco secret key not configured");
        }

        long amountInCents = order.getTotalAmount().multiply(BigDecimal.valueOf(100)).longValue();
        String successUrl = appFrontendUrl + "/payment-success.html?orderId=" + orderId;
        String cancelUrl = appFrontendUrl + "/cart.html"; // Or a specific cancel page
        String failureUrl = appFrontendUrl + "/cart.html?error=payment_failed";

        try {
            java.net.http.HttpClient client = java.net.http.HttpClient.newHttpClient();
            String jsonBody = String.format(
                    "{\"amount\":%d,\"currency\":\"ZAR\",\"successUrl\":\"%s\",\"cancelUrl\":\"%s\",\"failureUrl\":\"%s\"}",
                    amountInCents, successUrl, cancelUrl, failureUrl);

            java.net.http.HttpRequest request = java.net.http.HttpRequest.newBuilder()
                    .uri(java.net.URI.create("https://payments.yoco.com/api/checkouts"))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + yocoSecretKey)
                    .POST(java.net.http.HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            java.net.http.HttpResponse<String> response = client.send(request,
                    java.net.http.HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                String body = response.body();
                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                com.fasterxml.jackson.databind.JsonNode root = mapper.readTree(body);

                String redirectUrl = root.path("redirectUrl").asText(null);
                String checkoutId = root.path("id").asText(null);

                if (redirectUrl != null && checkoutId != null) {
                    order.setPaymentId(checkoutId);
                    order.setPaymentStatus("PENDING");
                    order.setPaymentMethod("YOCO_CHECKOUT");
                    orderRepository.save(order);

                    Map<String, String> result = new java.util.HashMap<>();
                    result.put("redirectUrl", redirectUrl);
                    result.put("checkoutId", checkoutId);
                    return result;
                } else {
                    throw new RuntimeException("Invalid response from Yoco: " + body);
                }
            } else {
                throw new RuntimeException("Yoco API Error: " + response.body());
            }

        } catch (Exception e) {
            throw new RuntimeException("Payment initiation failed: " + e.getMessage());
        }
    }

    public boolean verifyCheckout(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        String checkoutId = order.getPaymentId();
        if (checkoutId == null || checkoutId.isEmpty()) {
            throw new RuntimeException("No payment ID associated with order");
        }

        try {
            java.net.http.HttpClient client = java.net.http.HttpClient.newHttpClient();
            java.net.http.HttpRequest request = java.net.http.HttpRequest.newBuilder()
                    .uri(java.net.URI.create("https://payments.yoco.com/api/checkouts/" + checkoutId))
                    .header("Authorization", "Bearer " + yocoSecretKey)
                    .GET()
                    .build();

            java.net.http.HttpResponse<String> response = client.send(request,
                    java.net.http.HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                String body = response.body();
                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                com.fasterxml.jackson.databind.JsonNode root = mapper.readTree(body);
                String status = root.path("status").asText();

                if ("successful".equalsIgnoreCase(status) || "completed".equalsIgnoreCase(status)) {
                    markOrderAsPaid(orderId, checkoutId);
                    return true;
                } else {
                    return false;
                }
            } else {
                throw new RuntimeException("Failed to verify payment: " + response.body());
            }

        } catch (Exception e) {
            // Log error
            System.err.println("Verification error: " + e.getMessage());
            return false;
        }
    }

    @Transactional
    public Order updatePaymentStatus(Long orderId, String paymentId, String status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setPaymentId(paymentId);
        order.setPaymentStatus(status);

        return orderRepository.save(order);
    }

    @Transactional
    public Order markOrderAsPaid(Long orderId, String paymentId) {
        // Only update if not already paid to prevent duplicate emails etc invoked by
        // listener
        Order order = orderRepository.findById(orderId).orElseThrow();
        if (!"PAID".equalsIgnoreCase(order.getPaymentStatus())) {
            // Clear the cart on successful payment
            if (order.getUser() != null) {
                cartService.clearCart(order.getUser().getId());
                // Send email confirmation
                try {
                    // Force initialization of lazy collection before async call
                    order.getItems().forEach(item -> {
                        if (item.getProduct() != null) {
                            item.getProduct().getName();
                        }
                    });
                    if (order.getUser() != null) {
                        order.getUser().getUsername();
                    }
                    emailService.sendOrderConfirmation(order.getUser().getEmail(), order);
                    emailService.sendNewOrderAdminNotification(order);
                } catch (Exception e) {
                    System.err.println("Failed to send email: " + e.getMessage());
                }
            }
            return updatePaymentStatus(orderId, paymentId, "PAID");
        }
        return order;
    }

    @Transactional
    public Order markOrderAsFailed(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setPaymentStatus("FAILED");
        return orderRepository.save(order);
    }
}
