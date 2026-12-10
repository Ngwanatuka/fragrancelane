package com.perfume.ecom.service;

import com.perfume.ecom.entity.Product;
import com.perfume.ecom.entity.User;
import com.perfume.ecom.entity.Wishlist;
import com.perfume.ecom.repository.ProductRepository;
import com.perfume.ecom.repository.UserRepository;
import com.perfume.ecom.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    @Transactional
    public Wishlist getWishlistByUser(Long userId) {
        return wishlistRepository.findByUserId(userId)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId).orElseThrow();
                    Wishlist wishlist = new Wishlist();
                    wishlist.setUser(user);
                    return wishlistRepository.save(wishlist);
                });
    }

    @Transactional
    public Wishlist addToWishlist(Long userId, Long productId) {
        Wishlist wishlist = getWishlistByUser(userId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        boolean alreadyPresent = wishlist.getProducts().stream()
                .anyMatch(p -> p.getId() != null && p.getId().equals(productId));
        if (!alreadyPresent) {
            wishlist.getProducts().add(product);
        }
        return wishlistRepository.save(wishlist);
    }

    @Transactional
    public Wishlist removeFromWishlist(Long userId, Long productId) {
        Wishlist wishlist = getWishlistByUser(userId);
        wishlist.getProducts().removeIf(p -> p.getId() != null && p.getId().equals(productId));
        return wishlistRepository.save(wishlist);
    }

    @Transactional
    public Wishlist clearWishlist(Long userId) {
        Wishlist wishlist = getWishlistByUser(userId);
        wishlist.getProducts().clear();
        return wishlistRepository.save(wishlist);
    }
}
