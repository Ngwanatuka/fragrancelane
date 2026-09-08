package com.perfume.ecom.repository;

import com.perfume.ecom.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserId(Long userId);
    List<Order> findByStatusAndReviewEmailSentFalseAndDeliveredDateBefore(com.perfume.ecom.entity.OrderStatus status, java.time.LocalDateTime date);
}
