package com.perfume.ecom.controller;

import com.perfume.ecom.entity.Order;
import com.perfume.ecom.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import com.perfume.ecom.payload.AdminDashboardDTO;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
public class OrderManagementController {

    private final OrderService orderService;
    private final com.perfume.ecom.repository.OrderRepository orderRepository;
    private final com.perfume.ecom.service.EmailService emailService;

    @GetMapping
    // @PreAuthorize("hasRole('ADMIN')") // Logic disabled for demo simplicity
    // unless configured
    public List<Order> getAllOrders() {
        return orderService.getAllOrders();
    }

    @GetMapping("/dashboard")
    public ResponseEntity<AdminDashboardDTO> getDashboardMetrics() {
        List<Order> orders = orderService.getAllOrders().stream()
                .filter(o -> "PAID".equalsIgnoreCase(o.getPaymentStatus()))
                .toList();

        long totalOrders = orders.size();

        BigDecimal totalSales = orders.stream()
                .filter(o -> o.getStatus() != null && !"CANCELLED".equals(o.getStatus().name()))
                .map(o -> o.getTotalAmount() != null ? o.getTotalAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal averageOrderValue = BigDecimal.ZERO;
        if (totalOrders > 0) {
            averageOrderValue = totalSales.divide(BigDecimal.valueOf(totalOrders), 2, RoundingMode.HALF_UP);
        }

        // Calculate Daily Revenue for the last 7 days
        Map<String, BigDecimal> dailyRevenue = new LinkedHashMap<>();
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd");

        // Initialize last 7 days with 0
        for (int i = 6; i >= 0; i--) {
            dailyRevenue.put(today.minusDays(i).format(formatter), BigDecimal.ZERO);
        }

        // Aggregate sales
        orders.stream()
                .filter(o -> o.getStatus() != null && !"CANCELLED".equals(o.getStatus().name()))
                .filter(o -> o.getCreatedDate() != null
                        && !o.getCreatedDate().toLocalDate().isBefore(today.minusDays(6)))
                .forEach(o -> {
                    String dateKey = o.getCreatedDate().toLocalDate().format(formatter);
                    if (dailyRevenue.containsKey(dateKey)) {
                        BigDecimal amount = o.getTotalAmount() != null ? o.getTotalAmount() : BigDecimal.ZERO;
                        dailyRevenue.put(dateKey, dailyRevenue.get(dateKey).add(amount));
                    }
                });

        AdminDashboardDTO dto = new AdminDashboardDTO(totalOrders, totalSales, averageOrderValue, dailyRevenue);
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/{orderId}/status")
    public ResponseEntity<?> updateOrderStatus(@PathVariable Long orderId, @RequestBody Map<String, String> payload) {
        String status = payload.get("status");
        Order updatedOrder = orderService.updateOrderStatus(orderId, status);
        return ResponseEntity.ok(updatedOrder);
    }

    @PostMapping("/resend-failed-receipts")
    public ResponseEntity<Map<String, Object>> resendFailedReceipts() {
        List<Order> failedOrders = orderRepository.findAll().stream()
                .filter(o -> "PAID".equalsIgnoreCase(o.getPaymentStatus()) ||
                        (o.getStatus() != null && ("DELIVERED".equalsIgnoreCase(o.getStatus().name()) ||
                        "SHIPPED".equalsIgnoreCase(o.getStatus().name()))))
                .filter(o -> o.getReceiptEmailSent() == null || !o.getReceiptEmailSent())
                .toList();

        int successCount = 0;
        for (Order order : failedOrders) {
            try {
                // Eagerly initialize laziness
                order.getItems().forEach(item -> {
                    if (item.getProduct() != null)
                        item.getProduct().getName();
                });
                if (order.getUser() != null) {
                    order.getUser().getUsername();
                    emailService.sendOrderConfirmation(order.getUser().getEmail(), order);
                    emailService.sendNewOrderAdminNotification(order);
                    order.setReceiptEmailSent(true);
                    orderRepository.save(order);
                    successCount++;
                }
            } catch (Exception e) {
                System.err.println("Failed to resend email for order " + order.getId() + ": " + e.getMessage());
            }
        }
        return ResponseEntity.ok(Map.of("message",
                "Successfully resent " + successCount + " failed receipts out of " + failedOrders.size()));
    }

    @PostMapping("/{orderId}/resend-receipt")
    public ResponseEntity<Map<String, Object>> resendSingleReceipt(@PathVariable Long orderId) {
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new RuntimeException("Order not found"));
        try {
            order.getItems().forEach(item -> {
                if (item.getProduct() != null)
                    item.getProduct().getName();
            });
            if (order.getUser() != null) {
                order.getUser().getUsername();
                emailService.sendOrderConfirmation(order.getUser().getEmail(), order);
                emailService.sendNewOrderAdminNotification(order);
                order.setReceiptEmailSent(true);
                orderRepository.save(order);
                return ResponseEntity.ok(Map.of("message", "Receipt resent successfully"));
            }
            return ResponseEntity.badRequest().body(Map.of("error", "Order has no user"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{orderId}")
    public ResponseEntity<?> deleteOrder(@PathVariable Long orderId) {
        orderService.deleteOrder(orderId);
        return ResponseEntity.ok(Map.of("message", "Order " + orderId + " deleted successfully"));
    }
}
