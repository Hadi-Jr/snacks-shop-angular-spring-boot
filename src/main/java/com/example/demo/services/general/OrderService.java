package com.example.demo.services.general;

import com.example.demo.enums.CartStatus;
import com.example.demo.enums.OrderStatus;
import com.example.demo.enums.ProductStatus;
import com.example.demo.model.dtos.*;
import com.example.demo.model.entities.*;
import com.example.demo.repositories.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
@Transactional(readOnly = true)
public class OrderService {
    @Autowired private OrderRepo orders;
    @Autowired private CartItemRepo items;
    @Autowired private EntityManager entities;

    @Transactional
    public OrderResDto place(OrderReqDto request, Integer userId, String sessionId) {
        if (request.getCartId() == null) throw new ResponseStatusException(BAD_REQUEST, "Cart is required");
        Cart cart = entities.find(Cart.class, request.getCartId(), LockModeType.PESSIMISTIC_WRITE);
        if (cart == null || !Objects.equals(userId, cart.getUserId()) ||
                (userId == null && !Objects.equals(sessionId, cart.getSessionId()))) {
            // A guest may already have started another cart after the first submission.
            return orders.findByCartId(request.getCartId())
                    .filter(order -> Objects.equals(userId, order.getUserId()) && Objects.equals(sessionId, order.getSessionId()))
                    .map(this::receipt).orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
        }
        Optional<Order> existing = orders.findByCartId(cart.getId());
        if (existing.isPresent()) return receipt(existing.get());
        List<CartItem> lines = items.findAllByCartId(cart.getId());
        if (cart.getCartStatus() != CartStatus.ACTIVE || lines.isEmpty())
            throw new ResponseStatusException(CONFLICT, "An active nonempty cart is required");

        Order order = new Order();
        order.setName(required(request.getName()));
        order.setStreet(required(request.getStreet()));
        order.setCity(required(request.getCity()));
        order.setCountry(required(request.getCountry()));
        order.setZip(required(request.getZip()));
        order.setState(optional(request.getState()));
        order.setPhone(optional(request.getPhone()));
        order.setEmail(required(request.getEmail()));
        if (!order.getEmail().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))
            throw new ResponseStatusException(BAD_REQUEST, "Enter a valid email address");

        BigDecimal total = BigDecimal.ZERO;
        lines.sort(Comparator.comparing(CartItem::getProductId).thenComparing(CartItem::getId));
        for (CartItem item : lines) {
            Product product = entities.find(Product.class, item.getProductId(), LockModeType.PESSIMISTIC_WRITE);
            int quantity = item.getQuantity();
            if (product == null || product.getStatus() == ProductStatus.NOT_AVAILABLE ||
                    quantity < 1 || product.getQuantity() < quantity)
                throw new ResponseStatusException(CONFLICT, "Stock has changed");
            OrderLine line = new OrderLine();
            line.setProductId(product.getId());
            line.setProductName(product.getProductName());
            line.setQuantity(quantity);
            Double price = product.getSellingPrice();
            if (item.getVariationId() != null) {
                ProductVariation pack = entities.find(ProductVariation.class, item.getVariationId(), LockModeType.PESSIMISTIC_READ);
                if (pack == null || !product.getId().equals(pack.getProductId()))
                    throw new ResponseStatusException(CONFLICT, "Pack unavailable");
                price = pack.getVariationPrice();
                line.setVariationValue(pack.getOptionValue());
            }
            if (price == null || !Double.isFinite(price) || price < 0)
                throw new ResponseStatusException(CONFLICT, "Price unavailable");
            line.setPrice(BigDecimal.valueOf(price).setScale(2, RoundingMode.HALF_UP));
            total = total.add(line.getPrice().multiply(BigDecimal.valueOf(quantity)));
            product.setQuantity(product.getQuantity() - quantity);
            order.getLines().add(line);
        }
        Instant now = Instant.now();
        order.setOrderDate(Timestamp.from(now));
        order.setEstDeliveryDate(Date.from(now.plus(3, ChronoUnit.DAYS)));
        order.setOrderStatus(OrderStatus.Pending);
        order.setTrackingNumber(UUID.randomUUID().toString());
        order.setUserId(userId);
        order.setSessionId(sessionId);
        order.setCartId(cart.getId());
        order.setTotalAmount(total.doubleValue());
        cart.setCartStatus(CartStatus.ORDERED);
        Order saved = orders.save(order);
        saved.setOrderNumber("ORD-" + saved.getId());
        return receipt(saved);
    }

    private String optional(String value) {
        String text = value == null ? "" : value.trim();
        if (text.length() > 255) throw new ResponseStatusException(BAD_REQUEST, "Delivery field is too long");
        return text;
    }

    private String required(String value) {
        String text = optional(value);
        if (text.isEmpty()) throw new ResponseStatusException(BAD_REQUEST, "Complete the delivery details");
        return text;
    }

    private OrderResDto receipt(Order order) {
        OrderResDto dto = new OrderResDto();
        dto.setOrderId(order.getId());
        dto.setOrderNumber("ORD-" + order.getId());
        dto.setOrderDate(order.getOrderDate());
        dto.setEstDeliveryDate(order.getEstDeliveryDate());
        dto.setTrackingNumber(order.getTrackingNumber());
        dto.setOrderStatus(order.getOrderStatus());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setName(order.getName());
        dto.setEmail(order.getEmail());
        dto.setUserId(order.getUserId());
        dto.setStreet(order.getStreet());
        dto.setCity(order.getCity());
        dto.setState(order.getState());
        dto.setCountry(order.getCountry());
        dto.setZip(order.getZip());
        dto.setPhone(order.getPhone());
        dto.setProducts(List.copyOf(order.getLines()));
        return dto;
    }

    public List<OrderResDto> customerHistory(Integer id) {
        return orders.findAllByUserId(id).stream().map(this::receipt).toList();
    }

    public List<OrderResDto> guestHistory(String sessionId) {
        return orders.findAllBySessionId(sessionId).stream().map(this::receipt).toList();
    }

    public OrderResDto guestReceipt(String number, String sessionId) {
        var match = orders.findByOrderNumber(number);
        if (match.isEmpty() && number.matches("ORD-[1-9][0-9]{0,9}")) {
            long id = Long.parseLong(number.substring(4));
            if (id <= Integer.MAX_VALUE) match = orders.findById((int) id);
        }
        return match.filter(order -> sessionId.equals(order.getSessionId()))
                .map(this::receipt).orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
    }

    public List<OrderResDto> allOrders() {
        return orders.findAll().stream().map(this::receipt).toList();
    }

    @Transactional
    public void changeStatus(int id, OrderStatus next) {
        Order order = entities.find(Order.class, id, LockModeType.PESSIMISTIC_WRITE);
        if (order == null) throw new ResponseStatusException(NOT_FOUND);
        var current = order.getOrderStatus();
        if (current == next) return;
        if (!(current == OrderStatus.Pending && (next == OrderStatus.Shipped || next == OrderStatus.Cancelled)
                || current == OrderStatus.Shipped && next == OrderStatus.Delivered))
            throw new ResponseStatusException(CONFLICT, "Invalid order transition");
        if (next == OrderStatus.Cancelled) {
            if (order.getLines().isEmpty()) throw new ResponseStatusException(CONFLICT, "Older order has no inventory snapshot");
            for (var line : order.getLines()) {
                Product product = entities.find(Product.class, line.getProductId(), LockModeType.PESSIMISTIC_WRITE);
                if (product == null) throw new ResponseStatusException(CONFLICT, "Product no longer exists");
                product.setQuantity(Math.addExact(product.getQuantity(), line.getQuantity()));
            }
        }
        order.setOrderStatus(next);
    }
}
