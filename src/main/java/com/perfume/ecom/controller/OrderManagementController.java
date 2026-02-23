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

    @GetMapping
    // @PreAuthorize("hasRole('ADMIN')") // Logic disabled for demo simplicity
    // unless configured
    public List<Order> getAllOrders() {
        return orderService.getAllOrders();
    }

    @GetMapping("/dashboard")
    public ResponseEntity<AdminDashboardDTO> getDashboardMetrics() {
        List<Order> orders = orderService.getAllOrders();

        long totalOrders = orders.size();

        BigDecimal totalSales = orders.stream()
                .filter(o -> !"CANCELLED".equals(o.getStatus().name()))
                .map(Order::getTotalAmount)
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
                .filter(o -> !"CANCELLED".equals(o.getStatus().name()))
                .filter(o -> o.getCreatedDate() != null
                        && !o.getCreatedDate().toLocalDate().isBefore(today.minusDays(6)))
                .forEach(o -> {
                    String dateKey = o.getCreatedDate().toLocalDate().format(formatter);
                    if (dailyRevenue.containsKey(dateKey)) {
                        dailyRevenue.put(dateKey, dailyRevenue.get(dateKey).add(o.getTotalAmount()));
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

    @PostMapping("/resend-today-receipts")
    public ResponseEntity<Map<String, Object>> resendTodayReceipts(
            @Autowired com.perfume.ecom.service.EmailService emailService) {
        int count = orderService.resendTodayReceipts(emailService);
        return ResponseEntity.ok(Map.of("message", "Sent " + count + " receipts successfully"));
    }
}
