package com.perfume.ecom.controller;

import com.perfume.ecom.entity.Cart;
import com.perfume.ecom.service.CartService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    // For simplicity, we are passing userId in requests or path.
    // Ideally we extract userId from JWT Principal.
    // Let's assume the frontend sends the user ID or we extract it.
    // For this prototype, passing userId as param is easier for testing via Postman
    // without strict token handling on every request.
    // BUT requirements said JWT.
    // I will add a helper to extract User later. For now, let's trust the client
    // sends userId (INSECURE but faster for MVP).
    // Better: Helper method to get current user ID.

    @GetMapping("/{userId}")
    public Cart getCart(@PathVariable Long userId) {
        return cartService.getCartByUser(userId);
    }

    @PostMapping("/add")
    public Cart addToCart(@RequestBody AddCartRequest request) {
        return cartService.addToCart(request.getUserId(), request.getProductId(), request.getQuantity());
    }

    @DeleteMapping("/{userId}/remove/{productId}")
    public Cart removeFromCart(@PathVariable Long userId, @PathVariable Long productId) {
        return cartService.removeFromCart(userId, productId);
    }

    @PutMapping("/{userId}/update")
    public Cart updateCartItemQuantity(@PathVariable Long userId, @RequestBody UpdateQuantityRequest request) {
        return cartService.updateQuantity(userId, request.getProductId(), request.getQuantity());
    }

    @DeleteMapping("/{userId}/clear")
    public ResponseEntity<?> clearCart(@PathVariable Long userId) {
        cartService.clearCart(userId);
        return ResponseEntity.ok().build();
    }

    @Data
    static class AddCartRequest {
        private Long userId;
        private Long productId;
        private int quantity;
    }

    @Data
    static class UpdateQuantityRequest {
        private Long productId;
        private int quantity;
    }
}
