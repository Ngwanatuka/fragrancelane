package com.perfume.ecom.controller;

import com.perfume.ecom.service.PaymentService;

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
    private final com.perfume.ecom.repository.OrderRepository orderRepository;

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
            // Retrieve Order amount first to prevent fraud
            com.perfume.ecom.entity.Order order = orderRepository.findById(orderId)
                    .orElseThrow(() -> new RuntimeException("Order not found"));

            // Payment processing
            // In a real scenario, compare order.getTotalAmount() with what you expect or
            // just pass it to the service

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
