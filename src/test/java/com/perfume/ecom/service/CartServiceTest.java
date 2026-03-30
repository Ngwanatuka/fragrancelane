package com.perfume.ecom.service;

import com.perfume.ecom.entity.Cart;
import com.perfume.ecom.entity.CartItem;
import com.perfume.ecom.entity.Product;
import com.perfume.ecom.entity.User;
import com.perfume.ecom.repository.CartRepository;
import com.perfume.ecom.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CartService cartService;

    private User user;
    private Cart cart;
    private Product product1;
    private CartItem cartItem1;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);

        product1 = new Product();
        product1.setId(10L);
        product1.setPrice(new java.math.BigDecimal("100.0"));

        cart = new Cart();
        cart.setId(100L);
        cart.setUser(user);
        cart.setItems(new ArrayList<>());

        cartItem1 = new CartItem();
        cartItem1.setId(50L);
        cartItem1.setProduct(product1);
        cartItem1.setQuantity(2);
        cartItem1.setCart(cart);

        cart.getItems().add(cartItem1);
    }

    @Test
    void testUpdateQuantity_Increase() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);

        Cart updatedCart = cartService.updateQuantity(1L, 10L, 5);

        assertNotNull(updatedCart);
        assertEquals(1, updatedCart.getItems().size());
        assertEquals(5, updatedCart.getItems().get(0).getQuantity());
        verify(cartRepository).save(cart);
    }

    @Test
    void testUpdateQuantity_Decrease() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);

        Cart updatedCart = cartService.updateQuantity(1L, 10L, 1);

        assertNotNull(updatedCart);
        assertEquals(1, updatedCart.getItems().size());
        assertEquals(1, updatedCart.getItems().get(0).getQuantity());
    }

    @Test
    void testUpdateQuantity_ZeroRemovesItem() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);

        Cart updatedCart = cartService.updateQuantity(1L, 10L, 0);

        assertNotNull(updatedCart);
        assertTrue(updatedCart.getItems().isEmpty());
    }

    @Test
    void testUpdateQuantity_NegativeRemovesItem() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);

        Cart updatedCart = cartService.updateQuantity(1L, 10L, -1);

        assertNotNull(updatedCart);
        assertTrue(updatedCart.getItems().isEmpty());
    }
}
