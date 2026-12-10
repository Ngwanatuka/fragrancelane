package com.perfume.ecom.controller;

import com.perfume.ecom.entity.Wishlist;
import com.perfume.ecom.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
public class WishlistController {

    private final WishlistService wishlistService;

    @GetMapping("/{userId}")
    public Wishlist getWishlist(@PathVariable Long userId) {
        return wishlistService.getWishlistByUser(userId);
    }

    @PostMapping("/{userId}/add/{productId}")
    public Wishlist addToWishlist(@PathVariable Long userId, @PathVariable Long productId) {
        return wishlistService.addToWishlist(userId, productId);
    }

    @DeleteMapping("/{userId}/remove/{productId}")
    public Wishlist removeFromWishlist(@PathVariable Long userId, @PathVariable Long productId) {
        return wishlistService.removeFromWishlist(userId, productId);
    }

    @DeleteMapping("/{userId}/clear")
    public Wishlist clearWishlist(@PathVariable Long userId) {
        return wishlistService.clearWishlist(userId);
    }
}
