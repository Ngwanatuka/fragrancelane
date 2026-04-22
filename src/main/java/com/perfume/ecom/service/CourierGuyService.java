package com.perfume.ecom.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.*;

@Service
public class CourierGuyService {

    private final RestTemplate restTemplate;

    @Value("${COURIER_GUY_API_KEY:}")
    private String apiKey;

    private static final String RATES_URL = "https://api.shiplogic.com/v2/rates";

    public CourierGuyService(RestTemplate courierGuyRestTemplate) {
        this.restTemplate = courierGuyRestTemplate;
    }

    public BigDecimal getShippingRate(String city, String state, String address) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            System.err.println("Courier Guy API key is missing. Yielding to fallback.");
            return null; // Force fallback if no key
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            Map<String, Object> request = new HashMap<>();
            
            // Collection Address (Shop Address)
            Map<String, Object> collectionAddress = new HashMap<>();
            collectionAddress.put("type", "business");
            collectionAddress.put("company", "Fragrance Lane");
            collectionAddress.put("street_address", "442 Mzilikazi Rd, Umfayaneni");
            collectionAddress.put("local_area", "Tembisa");
            collectionAddress.put("city", "Tembisa");
            collectionAddress.put("zone", "Gauteng");
            collectionAddress.put("country", "ZA");
            request.put("collection_address", collectionAddress);

            // Delivery Address
            Map<String, Object> deliveryAddress = new HashMap<>();
            deliveryAddress.put("type", "residential");
            deliveryAddress.put("street_address", address != null && !address.trim().isEmpty() ? address : "10 Default Street");
            deliveryAddress.put("local_area", city != null && !city.trim().isEmpty() ? city : "Cape Town");
            deliveryAddress.put("city", city != null && !city.trim().isEmpty() ? city : "Cape Town");
            deliveryAddress.put("zone", state != null && !state.trim().isEmpty() ? state : "Western Cape");
            deliveryAddress.put("country", "ZA");
            request.put("delivery_address", deliveryAddress);

            // Parcels (Default Box)
            Map<String, Object> parcel = new HashMap<>();
            parcel.put("submitted_length_cm", 25);
            parcel.put("submitted_width_cm", 25);
            parcel.put("submitted_height_cm", 25);
            parcel.put("submitted_weight_kg", 2);
            request.put("parcels", Collections.singletonList(parcel));

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);
            
            System.out.println("Sending rate request to Courier Guy: " + request);
            ResponseEntity<Map> response = restTemplate.postForEntity(RATES_URL, entity, Map.class);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Object ratesObj = response.getBody().get("rates");
                if (ratesObj instanceof List) {
                    List<Map<String, Object>> rates = (List<Map<String, Object>>) ratesObj;
                    BigDecimal lowestRate = null;
                    for (Map<String, Object> rateData : rates) {
                        if (rateData.containsKey("rate")) {
                            Object costObj = rateData.get("rate");
                            BigDecimal currentRate = new BigDecimal(costObj.toString());
                            if (lowestRate == null || currentRate.compareTo(lowestRate) < 0) {
                                lowestRate = currentRate;
                            }
                        }
                    }
                    System.out.println("Courier Guy returned rate: " + lowestRate);
                    return lowestRate;
                }
            }
        } catch (org.springframework.web.client.HttpStatusCodeException e) {
            System.err.println("Courier Guy API call failed with status: " + e.getStatusCode());
            System.err.println("Response body: " + e.getResponseBodyAsString());
        } catch (Exception e) {
            System.err.println("Courier Guy API exception: " + e.getMessage());
        }
        return null;
    }
}
