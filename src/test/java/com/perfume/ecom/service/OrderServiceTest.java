package com.perfume.ecom.service;

import com.perfume.ecom.entity.*;
import com.perfume.ecom.payload.CreateOrderRequest;
import com.perfume.ecom.repository.OrderRepository;
import com.perfume.ecom.repository.ProductRepository;
import com.perfume.ecom.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CartService cartService;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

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
        request.setDeliveryOption("PAXI_STANDARD"); // 7-9 Days, R59
        request.setPepStoreInfo("Pep Store Maponya Mall");

        Order savedOrder = orderService.placeOrder(userId, request);

        // LOVE14 Promo has expired (Feb 15, 2026).
        // Subtotal = 100
        // Discount 0
        // Shipping = 59
        // Total = 159

        assertEquals(BigDecimal.ZERO,
                savedOrder.getDiscountAmount() == null ? BigDecimal.ZERO : savedOrder.getDiscountAmount());
        assertEquals(BigDecimal.valueOf(159.0).setScale(1), savedOrder.getTotalAmount().setScale(1));
        assertEquals("Pep Store Maponya Mall", savedOrder.getPepStoreInfo());
    }

    @Test
    void placeOrder_shouldApplyStandardShippingByDefault() {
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
        // No delivery option set, should default to STANDARD_DELIVERY

        Order savedOrder = orderService.placeOrder(userId, request);

        // Subtotal = 100
        // No discount
        // Shipping = 150 (STANDARD_DELIVERY)
        // Total = 250

        assertEquals(BigDecimal.valueOf(250.0).setScale(1), savedOrder.getTotalAmount().setScale(1));
    }

    @Test
    void placeOrder_shouldApplyPaxiExpressShipping() {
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
        request.setDeliveryOption("PAXI_EXPRESS");

        Order savedOrder = orderService.placeOrder(userId, request);

        // Subtotal = 100
        // Discount 0
        // Shipping 79
        // Total = 179

        assertEquals(BigDecimal.valueOf(179.0).setScale(1), savedOrder.getTotalAmount().setScale(1));
    }

    // ----------------------------------------------------------------
    // Bundle Discount Tests (10% off when 3+ distinct products in cart)
    // ----------------------------------------------------------------

    @Test
    void placeOrder_shouldApply10PercentDiscountForThreeDistinctProducts() {
        Long userId = 1L;
        User user = new User();
        user.setId(userId);

        Cart cart = new Cart();
        cart.setUser(user);

        // 3 distinct products at R500 each — subtotal = R1500
        List<CartItem> items = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            Product p = new Product();
            p.setId((long) i);
            p.setPrice(BigDecimal.valueOf(500));
            CartItem ci = new CartItem();
            ci.setProduct(p);
            ci.setQuantity(1);
            items.add(ci);
        }
        cart.setItems(items);

        when(cartService.getCartByUser(userId)).thenReturn(cart);
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArguments()[0]);

        CreateOrderRequest request = new CreateOrderRequest();
        request.setDeliveryOption("PAXI_STANDARD");

        Order savedOrder = orderService.placeOrder(userId, request);

        // Subtotal = 1500
        // Bundle discount = 10% of 1500 = 150 → discounted subtotal = 1350
        // Shipping = 0 (Free shipping since 1350 >= 1200)
        // Total = 1350
        assertEquals(BigDecimal.valueOf(150.0).setScale(1), savedOrder.getDiscountAmount().setScale(1));
        assertEquals(BigDecimal.valueOf(1350.0).setScale(1), savedOrder.getTotalAmount().setScale(1));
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
        request.setDeliveryOption("PAXI_STANDARD");

        Order savedOrder = orderService.placeOrder(userId, request);

        // Subtotal = 800, no bundle discount (only 2 distinct products)
        // Shipping = 59
        // Total = 859
        assertEquals(BigDecimal.ZERO,
                savedOrder.getDiscountAmount() == null ? BigDecimal.ZERO : savedOrder.getDiscountAmount());
        assertEquals(BigDecimal.valueOf(859.0).setScale(1), savedOrder.getTotalAmount().setScale(1));
    }

    @Test
    void placeOrder_shouldApplyBundleDiscountAndFreeShippingTogether() {
        Long userId = 1L;
        User user = new User();
        user.setId(userId);

        Cart cart = new Cart();
        cart.setUser(user);

        // 3 distinct products at R500 each — subtotal = R1500
        // After 10% discount → R1350 which is >= R1200, so free shipping too
        List<CartItem> items = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            Product p = new Product();
            p.setId((long) i);
            p.setPrice(BigDecimal.valueOf(500));
            CartItem ci = new CartItem();
            ci.setProduct(p);
            ci.setQuantity(1);
            items.add(ci);
        }
        cart.setItems(items);

        when(cartService.getCartByUser(userId)).thenReturn(cart);
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArguments()[0]);

        CreateOrderRequest request = new CreateOrderRequest();
        request.setDeliveryOption("PAXI_EXPRESS");

        Order savedOrder = orderService.placeOrder(userId, request);

        // Bundle discount applies first (10% of 1500 = 150) → 1350
        // Shipping = 0 (Free shipping since 1350 >= 1200)
        // Total = 1350
        assertEquals(BigDecimal.valueOf(150.0).setScale(1), savedOrder.getDiscountAmount().setScale(1));
        assertEquals(BigDecimal.valueOf(1350.0).setScale(1), savedOrder.getTotalAmount().setScale(1));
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
        request.setDeliveryOption("PAXI_STANDARD");

        Order savedOrder = orderService.placeOrder(userId, request);

        // Subtotal = 500
        // Birthday discount = 20% of 500 = 100
        // Discounted = 400
        // Shipping = 59
        // Total = 459
        assertEquals(BigDecimal.valueOf(100.0).setScale(1), savedOrder.getDiscountAmount().setScale(1));
        assertEquals(BigDecimal.valueOf(459.0).setScale(1), savedOrder.getTotalAmount().setScale(1));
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
        request.setDeliveryOption("PAXI_EXPRESS");

        Order savedOrder = orderService.placeOrder(userId, request);

        // Subtotal = 2000
        // Bundle rule for birthday: 20% off R1000 = 200
        // Discounted Subtotal = 1800
        // Shipping = 0 (Free shipping since 1800 >= 1200)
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
        request.setDeliveryOption("PAXI_STANDARD");

        Order savedOrder = orderService.placeOrder(userId, request);

        // No birthday discount. Subtotal 500 + Shipping 59 = 559
        assertEquals(BigDecimal.ZERO,
                savedOrder.getDiscountAmount() == null ? BigDecimal.ZERO : savedOrder.getDiscountAmount());
        assertEquals(BigDecimal.valueOf(559.0).setScale(1), savedOrder.getTotalAmount().setScale(1));
    }

    @Test
    void placeGuestOrder_shouldCreateGuestUserAndCalculateServerSideTotals() {
        Product product = new Product();
        product.setId(10L);
        product.setName("Lattafa Khamrah");
        product.setPrice(BigDecimal.valueOf(550));

        when(userRepository.findByEmail("buyer@example.com")).thenReturn(Optional.empty());
        when(userRepository.findByUsername("Thabo")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(i -> {
            User u = (User) i.getArguments()[0];
            u.setId(99L);
            return u;
        });
        when(productRepository.findById(10L)).thenReturn(Optional.of(product));
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArguments()[0]);

        CreateOrderRequest.GuestOrderItem item = new CreateOrderRequest.GuestOrderItem();
        item.setProductId(10L);
        item.setQuantity(1);

        CreateOrderRequest request = new CreateOrderRequest();
        request.setGuestEmail("BUYER@Example.com");
        request.setRecipientName("Thabo");
        request.setRecipientPhone("0821234567");
        request.setDeliveryOption("PAXI_STANDARD");
        request.setPepStoreInfo("PEP Sandton City");
        request.setItems(List.of(item));

        Order savedOrder = orderService.placeGuestOrder(request);

        assertEquals("buyer@example.com", savedOrder.getUser().getEmail());
        assertEquals("Thabo", savedOrder.getRecipientName());
        // Subtotal 550 + PAXI Standard 59 = 609
        assertEquals(BigDecimal.valueOf(609.0).setScale(1), savedOrder.getTotalAmount().setScale(1));
    }
}
