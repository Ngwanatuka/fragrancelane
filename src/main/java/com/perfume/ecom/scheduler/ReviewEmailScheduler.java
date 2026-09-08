package com.perfume.ecom.scheduler;

import com.perfume.ecom.entity.Order;
import com.perfume.ecom.entity.OrderStatus;
import com.perfume.ecom.repository.OrderRepository;
import com.perfume.ecom.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ReviewEmailScheduler {

    private final OrderRepository orderRepository;
    private final EmailService emailService;

    // Run every day at 9 AM
    @Scheduled(cron = "0 0 9 * * ?")
    @Transactional
    public void scheduleReviewEmails() {
        // Find orders delivered exactly or more than 14 days ago where email hasn't been sent yet
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(14);
        
        List<Order> eligibleOrders = orderRepository.findByStatusAndReviewEmailSentFalseAndDeliveredDateBefore(
                OrderStatus.DELIVERED, cutoffDate);

        for (Order order : eligibleOrders) {
            try {
                // Eagerly initialize lazily loaded properties if needed
                order.getItems().forEach(item -> {
                    if (item.getProduct() != null) {
                        item.getProduct().getName();
                    }
                });
                if (order.getUser() != null) {
                    order.getUser().getUsername();
                }
                
                emailService.sendReviewRequestEmail(order);
                order.setReviewEmailSent(true);
                orderRepository.save(order);
            } catch (Exception e) {
                System.err.println("Failed to process review email for order " + order.getId() + ": " + e.getMessage());
            }
        }
    }
}
