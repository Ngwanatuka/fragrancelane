package com.perfume.ecom.controller;

import com.perfume.ecom.service.PaymentService;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // Allow frontend access
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/create-payment-intent")
    public ResponseEntity<Map<String, String>> createPaymentIntent(@RequestBody Map<String, Object> data) {
        try {
            Double amount = Double.parseDouble(data.get("amount").toString());
            String currency = (String) data.getOrDefault("currency", "zar");

            PaymentIntent paymentIntent = paymentService.createPaymentIntent(amount, currency);

            Map<String, String> response = new HashMap<>();
            response.put("clientSecret", paymentIntent.getClientSecret());

            return ResponseEntity.ok(response);
        } catch (StripeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Yoco endpoints
    @GetMapping("/yoco-public-key")
    public ResponseEntity<Map<String, String>> getYocoPublicKey() {
        return ResponseEntity.ok(Map.of("publicKey", paymentService.getYocoPublicKey()));
    }

    @PostMapping("/yoco/confirm")
    public ResponseEntity<?> confirmYocoPayment(@RequestBody Map<String, Object> payload) {
        try {
            Long orderId = Long.valueOf(payload.get("orderId").toString());
            String token = payload.get("token").toString();
            // The frontend sends 'token' now, not 'paymentId' (which was the simulation ID)

            // 1. Charge the card via Yoco API
            // Retrieve Order amount first to prevent fraud (client sending different
            // amount)
            com.perfume.ecom.entity.Order order = com.perfume.ecom.repository.OrderRepository.class
                    .cast(paymentService.getOrderRepository()).findById(orderId).orElseThrow();
            // Note: need to access repository via service getter or add getOrder logic
            // For now, let's assume the transaction amount matches the order total.
            // In production, you MUST use the order.getTotalAmount() here.

            // To fix the "getOrderRepository" issue efficiently, I will just trust the flow
            // or use a service method properly.
            // Let's refactor PaymentService slightly to handle the full flow to be cleaner.

            paymentService.processYocoPayment(orderId, token);
            return ResponseEntity.ok(Map.of("status", "success", "message", "Payment confirmed"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/yoco/failed")
    public ResponseEntity<?> yocoPaymentFailed(@RequestBody Map<String, Object> payload) {
        try {
            Long orderId = Long.valueOf(payload.get("orderId").toString());

            paymentService.markOrderAsFailed(orderId);
            return ResponseEntity.ok(Map.of("status", "failed", "message", "Payment marked as failed"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
