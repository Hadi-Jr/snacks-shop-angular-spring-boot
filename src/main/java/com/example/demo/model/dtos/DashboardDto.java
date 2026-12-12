package com.example.demo.model.dtos;

import java.math.BigDecimal;
import java.util.List;

public record DashboardDto(long customers, long products, long orders, BigDecimal revenue, List<MonthSales> months, long pending, long lowStock, long soldOut, List<Object[]> bestsellers, List<String> recentOrders) {
    public record MonthSales(String month, BigDecimal revenue) {}
}
