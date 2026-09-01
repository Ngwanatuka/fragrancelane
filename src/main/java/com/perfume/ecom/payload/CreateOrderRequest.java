package com.perfume.ecom.payload;

import lombok.Data;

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
}
