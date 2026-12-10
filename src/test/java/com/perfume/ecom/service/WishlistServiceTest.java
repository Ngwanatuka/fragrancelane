package com.perfume.ecom.service;

import com.perfume.ecom.entity.Product;
import com.perfume.ecom.entity.User;
import com.perfume.ecom.entity.Wishlist;
import com.perfume.ecom.repository.ProductRepository;
import com.perfume.ecom.repository.UserRepository;
import com.perfume.ecom.repository.WishlistRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class WishlistServiceTest {

    @Mock
    private WishlistRepository wishlistRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private WishlistService wishlistService;

    private User user;
    private Product product1;
    private Product product2;
    private Wishlist wishlist;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);

        product1 = new Product();
        product1.setId(101L);
        product1.setName("Proud of You Absolute");
        product1.setPrice(new BigDecimal("340.00"));

        product2 = new Product();
        product2.setId(102L);
        product2.setName("Oud Wonder");
        product2.setPrice(new BigDecimal("300.00"));

        wishlist = new Wishlist();
        wishlist.setId(10L);
        wishlist.setUser(user);
        wishlist.setProducts(new ArrayList<>());
    }

    @Test
    void testAddToWishlist_AddsOnceWithoutDuplicates() {
        when(wishlistRepository.findByUserId(1L)).thenReturn(Optional.of(wishlist));
        when(productRepository.findById(101L)).thenReturn(Optional.of(product1));
        when(wishlistRepository.save(any(Wishlist.class))).thenAnswer(inv -> inv.getArgument(0));

        Wishlist first = wishlistService.addToWishlist(1L, 101L);
        assertEquals(1, first.getProducts().size());

        Wishlist second = wishlistService.addToWishlist(1L, 101L);
        assertEquals(1, second.getProducts().size());
    }

    @Test
    void testRemoveFromWishlist_RemovesOnlyTargetProduct() {
        wishlist.getProducts().add(product1);
        wishlist.getProducts().add(product2);

        when(wishlistRepository.findByUserId(1L)).thenReturn(Optional.of(wishlist));
        when(wishlistRepository.save(any(Wishlist.class))).thenAnswer(inv -> inv.getArgument(0));

        Wishlist updated = wishlistService.removeFromWishlist(1L, 101L);

        assertEquals(1, updated.getProducts().size());
        assertEquals(102L, updated.getProducts().get(0).getId());
    }

    @Test
    void testClearWishlist_EmptiesAllProducts() {
        wishlist.getProducts().add(product1);
        wishlist.getProducts().add(product2);

        when(wishlistRepository.findByUserId(1L)).thenReturn(Optional.of(wishlist));
        when(wishlistRepository.save(any(Wishlist.class))).thenAnswer(inv -> inv.getArgument(0));

        Wishlist cleared = wishlistService.clearWishlist(1L);

        assertTrue(cleared.getProducts().isEmpty());
        verify(wishlistRepository).save(wishlist);
    }
}
