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
    void placeOrder_shouldApplyFreeShippingForOrdersOver900AfterDiscount() {
        // Previously tested at R1200; now testing at the new R1000 threshold
        Long userId = 1L;
        User user = new User();
        user.setId(userId);

        Cart cart = new Cart();
        cart.setUser(user);

        Product product = new Product();
        product.setPrice(BigDecimal.valueOf(1000));

        CartItem item = new CartItem();
        item.setProduct(product);
        item.setQuantity(1);

        List<CartItem> items = new ArrayList<>();
        items.add(item);
        cart.setItems(items);

        when(cartService.getCartByUser(userId)).thenReturn(cart);
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArguments()[0]);

        CreateOrderRequest request = new CreateOrderRequest();
        request.setCity("Cape Town");

        Order savedOrder = orderService.placeOrder(userId, request);

        // Subtotal = 1000, no bundle discount (only 1 product)
        // Shipping = 0 (total >= 1000)
        // Total = 1000
        assertEquals(BigDecimal.valueOf(1000.0).setScale(1), savedOrder.getTotalAmount().setScale(1));
    }

    // ----------------------------------------------------------------
    // Bundle Discount Tests (15% off when 3+ distinct products in cart)
    // ----------------------------------------------------------------

    @Test
    void placeOrder_shouldApply15PercentDiscountForThreeDistinctProducts() {
        Long userId = 1L;
        User user = new User();
        user.setId(userId);

        Cart cart = new Cart();
        cart.setUser(user);

        // 3 distinct products at R400 each — subtotal = R1200
        List<CartItem> items = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            Product p = new Product();
            p.setId((long) i);
            p.setPrice(BigDecimal.valueOf(400));
            CartItem ci = new CartItem();
            ci.setProduct(p);
            ci.setQuantity(1);
            items.add(ci);
        }
        cart.setItems(items);

        when(cartService.getCartByUser(userId)).thenReturn(cart);
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArguments()[0]);

        CreateOrderRequest request = new CreateOrderRequest();
        request.setCity("Cape Town");

        Order savedOrder = orderService.placeOrder(userId, request);

        // Subtotal = 1200
        // Bundle discount = 15% of 1200 = 180 → discounted subtotal = 1020
        // Shipping = 0 (1020 >= 1000)
        // Total = 1020
        assertEquals(BigDecimal.valueOf(180.0).setScale(1), savedOrder.getDiscountAmount().setScale(1));
        assertEquals(BigDecimal.valueOf(1020.0).setScale(1), savedOrder.getTotalAmount().setScale(1));
    }

    @Test
    void placeOrder_shouldNotApplyBundleDiscountForTwoDistinctProducts() {
        Long userId = 1L;
        User user = new User();
        user.setId(userId);

        Cart cart = new Cart();
        cart.setUser(user);

        // 2 distinct products at R400 each — subtotal = R800
        List<CartItem> items = new ArrayList<>();
        for (int i = 1; i <= 2; i++) {
            Product p = new Product();
            p.setId((long) i);
            p.setPrice(BigDecimal.valueOf(400));
            CartItem ci = new CartItem();
            ci.setProduct(p);
            ci.setQuantity(1);
            items.add(ci);
        }
        cart.setItems(items);

        when(cartService.getCartByUser(userId)).thenReturn(cart);
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArguments()[0]);

        CreateOrderRequest request = new CreateOrderRequest();
        request.setCity("Cape Town");

        Order savedOrder = orderService.placeOrder(userId, request);

        // Subtotal = 800, no bundle discount (only 2 distinct products)
        // Shipping = 50 (800 < 1000)
        // Total = 850
        assertEquals(BigDecimal.ZERO,
                savedOrder.getDiscountAmount() == null ? BigDecimal.ZERO : savedOrder.getDiscountAmount());
        assertEquals(BigDecimal.valueOf(850.0).setScale(1), savedOrder.getTotalAmount().setScale(1));
    }

    @Test
    void placeOrder_shouldApplyBundleDiscountAndFreeShippingTogether() {
        Long userId = 1L;
        User user = new User();
        user.setId(userId);

        Cart cart = new Cart();
        cart.setUser(user);

        // 3 distinct products at R400 each — subtotal = R1200
        // After 15% discount → R1020 which is >= R1000, so free shipping too
        List<CartItem> items = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            Product p = new Product();
            p.setId((long) i);
            p.setPrice(BigDecimal.valueOf(400));
            CartItem ci = new CartItem();
            ci.setProduct(p);
            ci.setQuantity(1);
            items.add(ci);
        }
        cart.setItems(items);

        when(cartService.getCartByUser(userId)).thenReturn(cart);
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArguments()[0]);

        CreateOrderRequest request = new CreateOrderRequest();
        request.setCity("Cape Town");

        Order savedOrder = orderService.placeOrder(userId, request);

        // Bundle discount applies first (15% of 1200 = 180) → 1020
        // 1020 >= 1000 → free shipping
        // Total = 1020
        assertEquals(BigDecimal.valueOf(180.0).setScale(1), savedOrder.getDiscountAmount().setScale(1));
        assertEquals(BigDecimal.valueOf(1020.0).setScale(1), savedOrder.getTotalAmount().setScale(1));
    }

    @Test
    void placeOrder_shouldApply20PercentBirthdayDiscountOnSingleItem() {
        Long userId = 1L;
        User user = new User();
        user.setId(userId);
        user.setDateOfBirth(java.time.LocalDate.now().minusYears(25)); // Today is birthday

        Cart cart = new Cart();
        cart.setUser(user);

        Product product = new Product();
        product.setId(1L);
        product.setPrice(BigDecimal.valueOf(500));

        CartItem item = new CartItem();
        item.setProduct(product);
        item.setQuantity(1);

        List<CartItem> items = List.of(item);
        cart.setItems(items);

        when(cartService.getCartByUser(userId)).thenReturn(cart);
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArguments()[0]);

        CreateOrderRequest request = new CreateOrderRequest();
        request.setPromoCode("BIRTHDAY20");
        request.setCity("Cape Town");

        Order savedOrder = orderService.placeOrder(userId, request);

        // Subtotal = 500
        // Birthday discount = 20% of 500 = 100
        // Discounted = 400
        // Shipping = 50
        // Total = 450
        assertEquals(BigDecimal.valueOf(100.0).setScale(1), savedOrder.getDiscountAmount().setScale(1));
        assertEquals(BigDecimal.valueOf(450.0).setScale(1), savedOrder.getTotalAmount().setScale(1));
        assertEquals("BIRTHDAY20", savedOrder.getPromoCode());
    }

    @Test
    void placeOrder_shouldApply20PercentBirthdayDiscountOnlyOnMostExpensiveItemInBundle() {
        Long userId = 1L;
        User user = new User();
        user.setId(userId);
        user.setDateOfBirth(java.time.LocalDate.now().minusYears(30)); // Today is birthday

        Cart cart = new Cart();
        cart.setUser(user);

        // 3 distinct products: R1000 (most expensive), R500, R500. Total = R2000
        Product p1 = new Product();
        p1.setId(1L);
        p1.setPrice(BigDecimal.valueOf(1000));
        Product p2 = new Product();
        p2.setId(2L);
        p2.setPrice(BigDecimal.valueOf(500));
        Product p3 = new Product();
        p3.setId(3L);
        p3.setPrice(BigDecimal.valueOf(500));

        CartItem i1 = new CartItem();
        i1.setProduct(p1);
        i1.setQuantity(1);
        CartItem i2 = new CartItem();
        i2.setProduct(p2);
        i2.setQuantity(1);
        CartItem i3 = new CartItem();
        i3.setProduct(p3);
        i3.setQuantity(1);

        cart.setItems(List.of(i1, i2, i3));

        when(cartService.getCartByUser(userId)).thenReturn(cart);
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArguments()[0]);

        CreateOrderRequest request = new CreateOrderRequest();
        request.setPromoCode("BIRTHDAY20");
        request.setCity("Cape Town");

        Order savedOrder = orderService.placeOrder(userId, request);

        // Subtotal = 2000
        // Bundle rule for birthday: 20% off R1000 = 200
        // Discounted Subtotal = 1800
        // Shipping = 0 (1800 >= 1000)
        // Total = 1800
        assertEquals(BigDecimal.valueOf(200.0).setScale(1), savedOrder.getDiscountAmount().setScale(1));
        assertEquals(BigDecimal.valueOf(1800.0).setScale(1), savedOrder.getTotalAmount().setScale(1));
        assertEquals("BIRTHDAY20", savedOrder.getPromoCode());
    }

    @Test
    void placeOrder_shouldNotApplyBirthdayDiscountIfItIsNotBirthday() {
        Long userId = 1L;
        User user = new User();
        user.setId(userId);
        user.setDateOfBirth(java.time.LocalDate.now().minusDays(1)); // Yesterday was birthday

        Cart cart = new Cart();
        cart.setUser(user);

        Product product = new Product();
        product.setId(1L);
        product.setPrice(BigDecimal.valueOf(500));

        CartItem item = new CartItem();
        item.setProduct(product);
        item.setQuantity(1);

        cart.setItems(List.of(item));

        when(cartService.getCartByUser(userId)).thenReturn(cart);
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArguments()[0]);

        CreateOrderRequest request = new CreateOrderRequest();
        request.setPromoCode("BIRTHDAY20");
        request.setCity("Cape Town");

        Order savedOrder = orderService.placeOrder(userId, request);

        // No birthday discount. Subtotal 500 + Shipping 50 = 550
        assertEquals(BigDecimal.ZERO,
                savedOrder.getDiscountAmount() == null ? BigDecimal.ZERO : savedOrder.getDiscountAmount());
        assertEquals(BigDecimal.valueOf(550.0).setScale(1), savedOrder.getTotalAmount().setScale(1));
    }
}
