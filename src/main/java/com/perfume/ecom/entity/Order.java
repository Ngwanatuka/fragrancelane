package com.perfume.ecom.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private String promoCode;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    private LocalDateTime createdDate;
    private LocalDateTime deliveredDate;

    // Payment information
    private String paymentId; // Yoco payment/transaction ID
    private String paymentMethod; // e.g., "YOCO", "CARD"
    private String paymentStatus; // e.g., "PENDING", "PAID", "FAILED"

    // Shipping Information
    private String recipientName;
    private String recipientPhone;
    private String shippingAddress;
    private String city;
    private String state;
    private String zipCode;
    private String country;

    @Column(name = "receipt_email_sent")
    private Boolean receiptEmailSent;

    @Column(name = "review_email_sent")
    private Boolean reviewEmailSent = false;

    private String deliveryOption;
    
    @Column(name = "pep_store_info")
    private String pepStoreInfo;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<OrderItem> items;
}
