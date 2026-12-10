package com.perfume.ecom.service;

import com.perfume.ecom.entity.*;
import com.perfume.ecom.payload.CreateOrderRequest;
import com.perfume.ecom.repository.OrderRepository;
import com.perfume.ecom.repository.ProductRepository;
import com.perfume.ecom.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Transactional
    public Order placeOrder(Long userId, CreateOrderRequest request) {
        Cart cart = cartService.getCartByUser(userId);
        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }
        return buildAndSaveOrder(cart.getUser(), cart.getItems(), request);
    }

    @Transactional
    public Order placeGuestOrder(CreateOrderRequest request) {
        if (request == null || request.getGuestEmail() == null || !request.getGuestEmail().contains("@")) {
            throw new IllegalArgumentException("A valid email address is required for guest checkout");
        }
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("Cart is empty");
        }

        String normalizedEmail = request.getGuestEmail().trim().toLowerCase();
        User guestUser = userRepository.findByEmail(normalizedEmail).orElseGet(() -> {
            User newGuest = new User();
            newGuest.setEmail(normalizedEmail);
            newGuest.setRole(Role.USER);

            String baseName = (request.getRecipientName() != null && !request.getRecipientName().isBlank())
                    ? request.getRecipientName().trim()
                    : normalizedEmail.substring(0, normalizedEmail.indexOf('@'));
            String candidate = baseName;
            if (userRepository.findByUsername(candidate).isPresent()) {
                candidate = baseName + "_" + UUID.randomUUID().toString().substring(0, 6);
            }
            newGuest.setUsername(candidate);
            return userRepository.save(newGuest);
        });

        List<CartItem> guestItems = new ArrayList<>();
        for (CreateOrderRequest.GuestOrderItem itemReq : request.getItems()) {
            if (itemReq.getProductId() == null || itemReq.getQuantity() == null || itemReq.getQuantity() <= 0) {
                throw new IllegalArgumentException("Invalid product or quantity");
            }
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("Product not found: " + itemReq.getProductId()));
            CartItem ci = new CartItem();
            ci.setProduct(product);
            ci.setQuantity(itemReq.getQuantity());
            guestItems.add(ci);
        }

        return buildAndSaveOrder(guestUser, guestItems, request);
    }

    private Order buildAndSaveOrder(User user, List<CartItem> items, CreateOrderRequest request) {
        Order order = new Order();
        order.setUser(user);
        order.setCreatedDate(LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING);

        if (request != null) {
            order.setRecipientName(request.getRecipientName());
            order.setRecipientPhone(request.getRecipientPhone());
            order.setShippingAddress(request.getShippingAddress());
            order.setCity(request.getCity());
            order.setState(request.getState());
            order.setZipCode(request.getZipCode());
            order.setCountry(request.getCountry());

            BigDecimal subtotal = BigDecimal.ZERO;
            for (CartItem item : items) {
                subtotal = subtotal.add(item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            }

            long distinctProducts = items.stream().map(item -> item.getProduct().getId()).distinct().count();
            BigDecimal discountAmount = BigDecimal.ZERO;
            if (request.getPromoCode() != null && request.getPromoCode().equalsIgnoreCase("LOVE14")) {
                discountAmount = subtotal.multiply(BigDecimal.valueOf(0.14));
            } else if (distinctProducts >= 3) {
                discountAmount = subtotal.multiply(BigDecimal.valueOf(0.10));
            }

            BigDecimal discountedSubtotal = subtotal.subtract(discountAmount);

            if (discountedSubtotal.compareTo(BigDecimal.valueOf(1200)) >= 0) {
                order.setDeliveryOption(request.getDeliveryOption() != null ? request.getDeliveryOption() : "STANDARD_DELIVERY");
            } else {
                if ("PAXI_EXPRESS".equalsIgnoreCase(request.getDeliveryOption())) {
                    order.setDeliveryOption("PAXI_EXPRESS");
                } else if ("PAXI_STANDARD".equalsIgnoreCase(request.getDeliveryOption())) {
                    order.setDeliveryOption("PAXI_STANDARD");
                } else {
                    order.setDeliveryOption("STANDARD_DELIVERY");
                }
            }
            order.setPepStoreInfo(request.getPepStoreInfo());
        }

        List<OrderItem> orderItems = items.stream().map(cartItem -> {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(cartItem.getProduct());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPriceAtPurchase(cartItem.getProduct().getPrice());
            return orderItem;
        }).collect(Collectors.toList());

        order.setItems(orderItems);

        BigDecimal total = orderItems.stream()
                .map(item -> item.getPriceAtPurchase().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal discount = BigDecimal.ZERO;
        String promoCode = request != null ? request.getPromoCode() : null;

        long distinctProductCount = items.stream()
                .map(item -> item.getProduct().getId())
                .distinct()
                .count();

        // --- Birthday Promo Code Logic ---
        boolean isBirthdayApplied = false;
        if (promoCode != null && "BIRTHDAY20".equalsIgnoreCase(promoCode)) {
            java.time.LocalDate today = java.time.LocalDate.now();
            if (user.getDateOfBirth() != null &&
                    user.getDateOfBirth().getMonth() == today.getMonth() &&
                    user.getDateOfBirth().getDayOfMonth() == today.getDayOfMonth()) {

                if (distinctProductCount >= 3) {
                    BigDecimal maxPrice = items.stream()
                            .map(item -> item.getProduct().getPrice())
                            .max(BigDecimal::compareTo)
                            .orElse(BigDecimal.ZERO);
                    discount = maxPrice.multiply(BigDecimal.valueOf(0.20));
                } else {
                    discount = total.multiply(BigDecimal.valueOf(0.20));
                }
                order.setPromoCode("BIRTHDAY20");
                order.setDiscountAmount(discount);
                total = total.subtract(discount);
                isBirthdayApplied = true;
            }
        }

        // --- Bundle Discount (10% off when 3+ distinct products in cart) ---
        if (!isBirthdayApplied && distinctProductCount >= 3) {
            discount = total.multiply(BigDecimal.valueOf(0.10));
            order.setPromoCode("BUNDLE10");
            order.setDiscountAmount(discount);
            total = total.subtract(discount);
        }

        // --- Promo Code Discounts ---
        if (!isBirthdayApplied && promoCode != null && "LOVE14".equalsIgnoreCase(promoCode)) {
            LocalDateTime expiryDate = LocalDateTime.of(2026, 2, 15, 0, 0);
            if (LocalDateTime.now().isBefore(expiryDate)) {
                BigDecimal promoDiscount = total.multiply(BigDecimal.valueOf(0.14));
                discount = discount.add(promoDiscount);
                order.setPromoCode("LOVE14");
                order.setDiscountAmount(discount);
                total = total.subtract(promoDiscount);
            }
        }

        // --- Add Shipping Cost to Total ---
        BigDecimal finalShippingCost = BigDecimal.ZERO;
        if (total.compareTo(BigDecimal.valueOf(1200)) < 0) {
            if ("PAXI_EXPRESS".equals(order.getDeliveryOption())) {
                finalShippingCost = BigDecimal.valueOf(79);
            } else if ("PAXI_STANDARD".equals(order.getDeliveryOption())) {
                finalShippingCost = BigDecimal.valueOf(59);
            } else {
                finalShippingCost = BigDecimal.valueOf(150);
            }
        }

        order.setTotalAmount(total.add(finalShippingCost));
        return orderRepository.save(order);
    }

    public List<Order> getUserOrders(Long userId) {
        return orderRepository.findByUserId(userId);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @Transactional
    public Order updateOrderStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus(OrderStatus.valueOf(status));
        if (OrderStatus.DELIVERED.name().equalsIgnoreCase(status)) {
            order.setDeliveredDate(LocalDateTime.now());
        }
        return orderRepository.save(order);
    }

    @Transactional
    public void deleteOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        orderRepository.delete(order);
    }

    @Transactional
    public int resendTodayReceipts(EmailService emailService) {
        List<Order> todayOrders = orderRepository.findAll().stream()
                .filter(o -> "PAID".equalsIgnoreCase(o.getPaymentStatus()))
                .filter(o -> o.getCreatedDate() != null
                        && o.getCreatedDate().toLocalDate().isEqual(java.time.LocalDate.now()))
                .collect(Collectors.toList());

        int sentCount = 0;
        for (Order order : todayOrders) {
            try {
                order.getItems().forEach(item -> {
                    if (item.getProduct() != null) {
                        item.getProduct().getName();
                    }
                });
                if (order.getUser() != null) {
                    order.getUser().getUsername();
                    emailService.sendOrderConfirmation(order.getUser().getEmail(), order);
                    emailService.sendNewOrderAdminNotification(order);
                    sentCount++;
                }
            } catch (Exception e) {
                System.err.println("Failed to resend email for order " + order.getId() + ": " + e.getMessage());
            }
        }
        return sentCount;
    }
}
