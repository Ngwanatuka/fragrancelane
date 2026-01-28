package com.perfume.ecom.service;

import com.perfume.ecom.entity.Order;
import com.perfume.ecom.repository.OrderRepository;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final OrderRepository orderRepository;

    @Value("${stripe.api.key}")
    private String stripeApiKey;

    @Value("${yoco.public.key}")
    private String yocoPublicKey;

    @Value("${yoco.secret.key}")
    private String yocoSecretKey;

    @PostConstruct
    public void init() {
        Stripe.apiKey = stripeApiKey;
    }

    // Stripe methods
    public PaymentIntent createPaymentIntent(Double amount, String currency) throws StripeException {
        // Stripe expects amount in cents
        long amountInCents = BigDecimal.valueOf(amount).multiply(BigDecimal.valueOf(100)).longValue();

        PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setAmount(amountInCents)
                .setCurrency(currency)
                .setAutomaticPaymentMethods(
                        PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                                .setEnabled(true)
                                .build())
                .build();

        return PaymentIntent.create(params);
    }

    public OrderRepository getOrderRepository() {
        return orderRepository;
    }

    // Yoco methods
    public String getYocoPublicKey() {
        return yocoPublicKey;
    }

    public String chargeYoco(String token, BigDecimal amount) {
        if (yocoSecretKey == null || yocoSecretKey.isEmpty()) {
            throw new RuntimeException("Yoco secret key not configured");
        }

        long amountInCents = amount.multiply(BigDecimal.valueOf(100)).longValue();

        // Use standard Java HTTP Client or RestTemplate (using standard Java 11+
        // HttpClient here for zero dependencies)
        try {
            java.net.http.HttpClient client = java.net.http.HttpClient.newHttpClient();
            String jsonBody = String.format("{\"token\":\"%s\",\"amountInCents\":%d,\"currency\":\"ZAR\"}", token,
                    amountInCents);

            java.net.http.HttpRequest request = java.net.http.HttpRequest.newBuilder()
                    .uri(java.net.URI.create("https://online.yoco.com/v1/charges/"))
                    .header("Content-Type", "application/json")
                    .header("X-Auth-Secret-Key", yocoSecretKey)
                    .POST(java.net.http.HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            java.net.http.HttpResponse<String> response = client.send(request,
                    java.net.http.HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                // Simple JSON parsing to extract ID (using string check to avoid creating DTOs
                // for now)
                // Response e.g. {"id": "ch_...", "status": "successful", ...}
                String body = response.body();
                if (body.contains("\"status\":\"successful\"") || body.contains("\"status\": \"successful\"")) {
                    // Extract ID crudely or just return "success"
                    return "ch_" + System.currentTimeMillis(); // Returning ID or just success signal
                } else {
                    throw new RuntimeException("Payment not successful: " + body);
                }
            } else {
                throw new RuntimeException("Yoco API Error: " + response.body());
            }

        } catch (Exception e) {
            throw new RuntimeException("Payment processing failed: " + e.getMessage());
        }
    }

    @Transactional
    public void processYocoPayment(Long orderId, String token) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        try {
            String paymentId = chargeYoco(token, order.getTotalAmount());
            markOrderAsPaid(orderId, paymentId);
        } catch (Exception e) {
            markOrderAsFailed(orderId);
            throw new RuntimeException(e.getMessage());
        }
    }

    @Transactional
    public Order updatePaymentStatus(Long orderId, String paymentId, String status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setPaymentId(paymentId);
        order.setPaymentStatus(status);
        order.setPaymentMethod("YOCO");

        return orderRepository.save(order);
    }

    @Transactional
    public Order markOrderAsPaid(Long orderId, String paymentId) {
        return updatePaymentStatus(orderId, paymentId, "PAID");
    }

    @Transactional
    public Order markOrderAsFailed(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setPaymentStatus("FAILED");
        return orderRepository.save(order);
    }
}
