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

    // Yoco methods
    public String getYocoPublicKey() {
        return yocoPublicKey;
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
