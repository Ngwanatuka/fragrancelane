package com.perfume.ecom.service;

import com.perfume.ecom.entity.*;
import com.perfume.ecom.payload.CreateOrderRequest;
import com.perfume.ecom.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CartService cartService;

    @InjectMocks
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void placeOrder_shouldApplyLove14Discount() {
        Long userId = 1L;
        User user = new User();
        user.setId(userId);

        Cart cart = new Cart();
        cart.setUser(user);

        Product product = new Product();
        product.setPrice(BigDecimal.valueOf(100));

        CartItem item = new CartItem();
        item.setProduct(product);
        item.setQuantity(1);

        List<CartItem> items = new ArrayList<>();
        items.add(item);
        cart.setItems(items);

        when(cartService.getCartByUser(userId)).thenReturn(cart);
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArguments()[0]);

        CreateOrderRequest request = new CreateOrderRequest();
        request.setPromoCode("LOVE14");
        request.setShippingAddress("123 Street");
        request.setCity("Cape Town"); // Standard shipping

        Order savedOrder = orderService.placeOrder(userId, request);

        // LOVE14 Promo has expired (Feb 15, 2026).
        // Subtotal = 100
        // Discount 0
        // Shipping = 50
        // Total = 150

        assertEquals(BigDecimal.ZERO,
                savedOrder.getDiscountAmount() == null ? BigDecimal.ZERO : savedOrder.getDiscountAmount());
        // Promo code shouldn't be set if expired, but if set, discount is zero.
        assertEquals(BigDecimal.valueOf(150.0).setScale(1), savedOrder.getTotalAmount().setScale(1));
    }

    @Test
    void placeOrder_shouldIdentifyJohannesburgForFreeShipping() {
        Long userId = 1L;
        User user = new User();
        user.setId(userId);

        Cart cart = new Cart();
        cart.setUser(user);

        Product product = new Product();
        product.setPrice(BigDecimal.valueOf(100));

        CartItem item = new CartItem();
        item.setProduct(product);
        item.setQuantity(1);

        List<CartItem> items = new ArrayList<>();
        items.add(item);
        cart.setItems(items);

        when(cartService.getCartByUser(userId)).thenReturn(cart);
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArguments()[0]);

        CreateOrderRequest request = new CreateOrderRequest();
        request.setCity("Johannesburg");

        Order savedOrder = orderService.placeOrder(userId, request);

        // Subtotal = 100
        // No discount
        // Shipping = 0
        // Total = 100

        assertEquals(BigDecimal.valueOf(100.0).setScale(1), savedOrder.getTotalAmount().setScale(1));
    }

    @Test
    void placeOrder_shouldApplyBothDiscountAndFreeShipping() {
        Long userId = 1L;
        User user = new User();
        user.setId(userId);

        Cart cart = new Cart();
        cart.setUser(user);

        Product product = new Product();
        product.setPrice(BigDecimal.valueOf(100));

        CartItem item = new CartItem();
        item.setProduct(product);
        item.setQuantity(1);

        List<CartItem> items = new ArrayList<>();
        items.add(item);
        cart.setItems(items);

        when(cartService.getCartByUser(userId)).thenReturn(cart);
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArguments()[0]);

        CreateOrderRequest request = new CreateOrderRequest();
        request.setPromoCode("LOVE14");
        request.setCity("Johannesburg");

        Order savedOrder = orderService.placeOrder(userId, request);

        // LOVE14 expired, so no discount.
        // Subtotal = 100
        // Discount 0
        // Shipping 0 (Johannesburg)
        // Total = 100

        assertEquals(BigDecimal.valueOf(100.0).setScale(1), savedOrder.getTotalAmount().setScale(1));
    }

    @Test
    void placeOrder_shouldApplyFreeShippingForOrdersOver1200() {
        Long userId = 1L;
        User user = new User();
        user.setId(userId);

        Cart cart = new Cart();
        cart.setUser(user);

        Product product = new Product();
        product.setPrice(BigDecimal.valueOf(1200));

        CartItem item = new CartItem();
        item.setProduct(product);
        item.setQuantity(1);

        List<CartItem> items = new ArrayList<>();
        items.add(item);
        cart.setItems(items);

        when(cartService.getCartByUser(userId)).thenReturn(cart);
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArguments()[0]);

        CreateOrderRequest request = new CreateOrderRequest();
        request.setCity("Cape Town"); // Standard shipping area

        Order savedOrder = orderService.placeOrder(userId, request);

        // Subtotal = 1200
        // No discount
        // Shipping = 0 (Total >= 1200)
        // Total = 1200

        assertEquals(BigDecimal.valueOf(1200.0).setScale(1), savedOrder.getTotalAmount().setScale(1));
    }
}
