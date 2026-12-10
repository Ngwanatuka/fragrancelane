package com.perfume.ecom.payload;

import lombok.Data;

import java.util.List;

@Data
public class CreateOrderRequest {
    private String recipientName;
    private String recipientPhone;
    private String shippingAddress;
    private String city;
    private String state;
    private String zipCode;
    private String country;
    private String promoCode;
    private String deliveryOption;
    private String pepStoreInfo;

    // Guest checkout fields
    private String guestEmail;
    private List<GuestOrderItem> items;

    @Data
    public static class GuestOrderItem {
        private Long productId;
        private Integer quantity;
    }
}
