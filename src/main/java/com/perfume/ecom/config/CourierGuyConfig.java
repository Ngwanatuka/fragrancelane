package com.perfume.ecom.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class CourierGuyConfig {

    @Bean
    public RestTemplate courierGuyRestTemplate() {
        return new RestTemplate();
    }
}
