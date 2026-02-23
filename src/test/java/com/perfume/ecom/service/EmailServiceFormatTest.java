package com.perfume.ecom.service;

import com.perfume.ecom.entity.Order;
import com.perfume.ecom.entity.OrderItem;
import com.perfume.ecom.entity.Product;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class EmailServiceFormatTest {

    @Test
    public void testFormat() throws Exception {
        EmailService es = new EmailService(null, null);
        Order o = new Order();
        o.setId(100L);
        o.setCreatedDate(LocalDateTime.now());
        o.setTotalAmount(new BigDecimal("1200.00"));

        OrderItem item = new OrderItem();
        Product p = new Product();
        p.setName("Test Perfume");
        item.setProduct(p);
        item.setQuantity(2);
        item.setPriceAtPurchase(new BigDecimal("500.00"));

        o.setItems(List.of(item));

        java.lang.reflect.Method method = EmailService.class.getDeclaredMethod("buildOrderEmail", Order.class);
        method.setAccessible(true);
        String html = (String) method.invoke(es, o);
        System.out.println("Generated HTML length: " + html.length());
    }
}
