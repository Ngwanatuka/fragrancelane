package com.perfume.ecom.payload;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminDashboardDTO {
    private long totalOrders;
    private BigDecimal totalSales;
    private BigDecimal averageOrderValue;
    private Map<String, BigDecimal> dailyRevenue;
}
