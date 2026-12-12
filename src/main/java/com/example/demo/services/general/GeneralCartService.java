package com.example.demo.services.general;

import com.example.demo.enums.CartStatus;
import com.example.demo.enums.ProductStatus;
import com.example.demo.model.dtos.CartDto;
import com.example.demo.model.dtos.CartItemDto;
import com.example.demo.model.entities.*;
import com.example.demo.repositories.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import com.example.demo.model.dtos.OrderReqDto;
import com.example.demo.model.dtos.OrderResDto;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
public class GeneralCartService {
    @Autowired private CartRepo carts;
    @Autowired private CartItemRepo items;
    @Autowired private ProductRepo products;
    @Autowired private ProductVariationRepo variations;
    @Autowired private ProductImageRepo images;
    @Autowired private TransactionTemplate transactions;

    @Autowired private OrderService orders;

    public synchronized OrderResDto checkout(OrderReqDto request, Integer userId, String sessionId) {
        return orders.place(request, userId, sessionId);
    }

    private Optional<Cart> active(Integer userId, String sessionId) {
        if (userId != null) return carts.findByUserIdAndCartStatus(userId, CartStatus.ACTIVE);
        return carts.findBySessionIdAndCartStatus(sessionId, CartStatus.ACTIVE);
    }

    // Serialize cart writes through commit in this single-instance shop.
    public synchronized void add(Integer userId, String sessionId, int productId, Integer variationId, int quantity) {
        transactions.executeWithoutResult(status -> {
            if (quantity < 1) throw new ResponseStatusException(BAD_REQUEST, "Choose a positive quantity");
            Product product = products.findById(productId).orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
            boolean valid = variations.findByProductId(productId).stream()
                    .anyMatch(option -> Objects.equals(option.getVariationId(), variationId));
            if (!valid && (variationId != null || !product.getVariations().isEmpty()))
                throw new ResponseStatusException(BAD_REQUEST, "Choose a valid pack size");
            Cart cart = active(userId, sessionId).orElseGet(() -> {
                if (sessionId != null) {
                    carts.findBySessionId(sessionId).ifPresent(previous -> {
                        previous.setSessionId(null);
                        carts.saveAndFlush(previous);
                    });
                }
                Cart created = new Cart();
                created.setUserId(userId);
                created.setSessionId(sessionId);
                created.setCartStatus(CartStatus.ACTIVE);
                return carts.save(created);
            });
            checkStock(cart.getId(), product, quantity);
            CartItem item = items.findByCartIdAndProductIdAndVariationId(cart.getId(), productId, variationId)
                    .orElseGet(CartItem::new);
            item.setCartId(cart.getId());
            item.setProductId(productId);
            item.setVariationId(variationId);
            item.setQuantity(quantity + (item.getQuantity() == null ? 0 : item.getQuantity()));
            items.save(item);
        });
    }

    private void checkStock(int cartId, Product product, int extra) {
        long inCart = items.findAllByCartId(cartId).stream()
                .filter(item -> item.getProductId().equals(product.getId()))
                .mapToLong(CartItem::getQuantity).sum();
        if (product.getStatus() == ProductStatus.NOT_AVAILABLE || inCart + extra > product.getQuantity())
            throw new ResponseStatusException(CONFLICT, "Insufficient stock");
    }

    public synchronized void change(Integer userId, String sessionId, int itemId, int delta) {
        transactions.executeWithoutResult(status -> {
            Cart cart = active(userId, sessionId).orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
            CartItem item = items.findById(itemId).filter(line -> cart.getId().equals(line.getCartId()))
                    .orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
            if (delta == 0 || item.getQuantity() + delta <= 0) {
                items.delete(item);
            } else {
                if (delta > 0) checkStock(cart.getId(), item.getProduct(), delta);
                item.setQuantity(item.getQuantity() + delta);
            }
        });
    }

    @Transactional(readOnly = true)
    public CartDto get(Integer userId, String sessionId) {
        CartDto result = new CartDto();
        List<CartItemDto> lines = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        Optional<Cart> cart = active(userId, sessionId);
        if (cart.isPresent()) {
            result.setCartId(cart.get().getId());
            for (CartItem item : items.findAllByCartId(result.getCartId())) {
                Product product = item.getProduct();
                CartItemDto line = new CartItemDto();
                line.setCartItemId(item.getId());
                line.setProductId(product.getId());
                line.setProductName(product.getProductName());
                line.setBrand(product.getBrand());
                line.setStock(product.getStatus() == ProductStatus.NOT_AVAILABLE ? 0 : product.getQuantity());
                line.setOrderVolume(item.getQuantity());
                line.setPrice(product.getSellingPrice());
                if (item.getVariationId() != null) {
                    ProductVariation option = variations.findById(item.getVariationId()).orElseThrow(() -> new ResponseStatusException(CONFLICT, "Pack no longer available"));
                    line.setPrice(option.getVariationPrice());
                    line.setVariationValue(option.getOptionValue());
                }
                line.setPrice(BigDecimal.valueOf(line.getPrice()).setScale(2, RoundingMode.HALF_UP).doubleValue());
                images.findByProductId(product.getId()).stream().findFirst().ifPresent(image -> line.setReturnedImage(image.getImage()));
                lines.add(line);
                total = total.add(BigDecimal.valueOf(line.getPrice()).multiply(BigDecimal.valueOf(item.getQuantity())));
            }
        }
        result.setCartItems(lines);
        result.setTotalAmount(total.doubleValue());
        return result;
    }
}
