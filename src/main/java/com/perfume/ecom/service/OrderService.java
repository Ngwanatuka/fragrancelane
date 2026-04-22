package com.perfume.ecom.service;

import com.perfume.ecom.entity.*;
import com.perfume.ecom.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final CourierGuyService courierGuyService;

    @Transactional
    public Order placeOrder(Long userId, com.perfume.ecom.payload.CreateOrderRequest request) {
        Cart cart = cartService.getCartByUser(userId);
        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        Order order = new Order();
        order.setUser(cart.getUser());
        order.setCreatedDate(LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING);

        if (request != null) {
            order.setRecipientName(request.getRecipientName());
            order.setShippingAddress(request.getShippingAddress());
            order.setCity(request.getCity());
            order.setState(request.getState());
            order.setZipCode(request.getZipCode());
            order.setCountry(request.getCountry());
        }

        List<OrderItem> orderItems = cart.getItems().stream().map(cartItem -> {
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

        // --- Bundle Discount (15% off when 3+ distinct products in cart) ---
        BigDecimal discount = BigDecimal.ZERO;
        String promoCode = request != null ? request.getPromoCode() : null;

        long distinctProductCount = cart.getItems().stream()
                .map(item -> item.getProduct().getId())
                .distinct()
                .count();

        // --- Birthday Promo Code Logic ---
        boolean isBirthdayApplied = false;
        if (promoCode != null && "BIRTHDAY20".equalsIgnoreCase(promoCode)) {
            User user = cart.getUser();
            java.time.LocalDate today = java.time.LocalDate.now();
            if (user.getDateOfBirth() != null &&
                    user.getDateOfBirth().getMonth() == today.getMonth() &&
                    user.getDateOfBirth().getDayOfMonth() == today.getDayOfMonth()) {

                if (distinctProductCount >= 3) {
                    // Bundle: 20% off most expensive item
                    BigDecimal maxPrice = cart.getItems().stream()
                            .map(item -> item.getProduct().getPrice())
                            .max(BigDecimal::compareTo)
                            .orElse(BigDecimal.ZERO);
                    discount = maxPrice.multiply(BigDecimal.valueOf(0.20));
                } else {
                    // Single/Few items: 20% off total
                    discount = total.multiply(BigDecimal.valueOf(0.20));
                }
                order.setPromoCode("BIRTHDAY20");
                order.setDiscountAmount(discount);
                total = total.subtract(discount);
                isBirthdayApplied = true;
            }
        }

        if (!isBirthdayApplied && distinctProductCount >= 3) {
            discount = total.multiply(BigDecimal.valueOf(0.15));
            order.setPromoCode("BUNDLE15");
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

        // --- Shipping Logic (free over R1200, Johannesburg, or CourierGuy realtime rates) ---
        BigDecimal shippingCost = BigDecimal.valueOf(50);
        String city = request != null ? request.getCity() : "";
        String state = request != null ? request.getState() : "";
        String address = request != null ? request.getShippingAddress() : "";

        if ((city != null && city.toLowerCase().contains("johannesburg")) ||
                (state != null && state.toLowerCase().contains("johannesburg")) ||
                (address != null && address.toLowerCase().contains("johannesburg")) ||
                (total.compareTo(BigDecimal.valueOf(1200)) >= 0)) {
            shippingCost = BigDecimal.ZERO;
        } else {
            // Fetch live rate from Courier Guy
            BigDecimal apiRate = courierGuyService.getShippingRate(city, state, address);
            if (apiRate != null) {
                shippingCost = apiRate;
            }
        }

        order.setTotalAmount(total.add(shippingCost));

        Order savedOrder = orderRepository.save(order);

        // Do not clear cart here. Wait for payment success.
        // cart.getItems().clear();

        return savedOrder;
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
        return orderRepository.save(order);
    }

    @Transactional
    public void deleteOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        orderRepository.delete(order);
    }

    @Transactional
    public int resendTodayReceipts(com.perfume.ecom.service.EmailService emailService) {
        List<Order> todayOrders = orderRepository.findAll().stream()
                .filter(o -> "PAID".equalsIgnoreCase(o.getPaymentStatus()))
                .filter(o -> o.getCreatedDate() != null
                        && o.getCreatedDate().toLocalDate().isEqual(java.time.LocalDate.now()))
                .collect(Collectors.toList());

        int sentCount = 0;
        for (Order order : todayOrders) {
            try {
                // Eagerly initialize lazily loaded properties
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
