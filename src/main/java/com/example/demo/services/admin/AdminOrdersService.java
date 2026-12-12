package com.example.demo.services.admin;

import com.example.demo.model.dtos.OrderResDto;
import com.example.demo.repositories.OrderRepo;
import com.example.demo.services.general.OrderService;
import java.util.List;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import com.example.demo.model.dtos.DashboardDto;
import com.example.demo.enums.OrderStatus;
import com.example.demo.enums.UserRole;
import com.example.demo.repositories.ProductRepo;
import com.example.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AdminOrdersService {
    @Autowired private OrderRepo orders;
    @Autowired private OrderService service;

    @Autowired private ProductRepo products;
    @Autowired private UserRepo users;

    @Autowired private jakarta.persistence.EntityManager db;

    public DashboardDto dashboard() {
        YearMonth current = YearMonth.now();
        var months = new LinkedHashMap<YearMonth, BigDecimal>();
        for (int i = 5; i >= 0; i--) months.put(current.minusMonths(i), BigDecimal.ZERO);
        BigDecimal revenue = BigDecimal.ZERO;
        var rows = orders.findAllProjectedBy();
        for (var order : rows) {
            if (order.getOrderStatus() == OrderStatus.Cancelled || order.getTotalAmount() == null) continue;
            BigDecimal amount = BigDecimal.valueOf(order.getTotalAmount());
            revenue = revenue.add(amount);
            if (order.getOrderDate() != null) {
                YearMonth month = YearMonth.from(order.getOrderDate().toLocalDateTime());
                months.computeIfPresent(month, (key, sum) -> sum.add(amount));
            }
        }
        var series = months.entrySet().stream().map(entry ->
                new DashboardDto.MonthSales(entry.getKey().toString(), entry.getValue())).toList();
        return new DashboardDto(users.countByUserRole(UserRole.CUSTOMER), products.count(), rows.size(), revenue, series,
            rows.stream().filter(o -> o.getOrderStatus() == OrderStatus.Pending).count(),
            db.createQuery("select count(p) from Product p where quantity between 1 and 5", Long.class).getSingleResult(),
            db.createQuery("select count(p) from Product p where quantity = 0", Long.class).getSingleResult(),
            db.createQuery("select l.productName, sum(l.quantity) from Order o join o.lines l where o.orderStatus <> :cancel group by l.productName order by sum(l.quantity) desc", Object[].class)
                .setParameter("cancel", OrderStatus.Cancelled).setMaxResults(5).getResultList(),
            db.createQuery("select o.id from Order o order by o.orderDate desc, o.id desc", Integer.class)
                .setMaxResults(5).getResultList().stream().map(id -> "ORD-" + id).toList());
    }

    public List<OrderResDto> getAllOrders() { return service.allOrders(); }
    public int getTotalOrders() { return Math.toIntExact(orders.count()); }
    public double getRevenue() { return dashboard().revenue().doubleValue(); }
}
