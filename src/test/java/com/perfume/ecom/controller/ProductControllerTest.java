package com.perfume.ecom.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.perfume.ecom.entity.Product;
import com.perfume.ecom.security.JwtUtils;
import com.perfume.ecom.security.UserDetailsServiceImpl;
import com.perfume.ecom.security.UserDetailsServiceImpl;
import com.perfume.ecom.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import org.springframework.data.domain.Pageable;
import javax.sql.DataSource;
import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
@AutoConfigureMockMvc(addFilters = false)
public class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @MockBean
    private UserDetailsServiceImpl userDetailsService;

    @MockBean
    private JwtUtils jwtUtils;

    @MockBean
    private DataSource dataSource;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser
    public void testGetAllProducts() throws Exception {
        Page<Product> page = new PageImpl<>(Collections.singletonList(new Product()), PageRequest.of(0, 10), 1);
        when(productService.getAllProducts(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/products").param("seasonal", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    @WithMockUser
    public void testGetProductById_whenProductExists() throws Exception {
        Product product = new Product();
        product.setId(1L);
        product.setName("Test Perfume");

        when(productService.getProductById(1L)).thenReturn(Optional.of(product));

        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Test Perfume"));
    }

    @Test
    @WithMockUser
    public void testGetProductById_whenProductDoesNotExist() throws Exception {
        when(productService.getProductById(anyLong())).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    public void testCreateProduct() throws Exception {
        Product productToCreate = new Product();
        productToCreate.setName("New Perfume");

        Product savedProduct = new Product();
        savedProduct.setId(1L);
        savedProduct.setName("New Perfume");

        when(productService.saveProduct(any(Product.class))).thenReturn(savedProduct);

        mockMvc.perform(post("/api/products").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(productToCreate)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("New Perfume"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    public void testUpdateProduct_whenProductExists() throws Exception {
        Product existingProduct = new Product();
        existingProduct.setId(1L);
        existingProduct.setName("Old Name");

        Product productUpdates = new Product();
        productUpdates.setName("New Name");

        when(productService.getProductById(1L)).thenReturn(Optional.of(existingProduct));
        when(productService.saveProduct(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(put("/api/products/1").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(productUpdates)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("New Name"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    public void testUpdateProduct_whenProductDoesNotExist() throws Exception {
        Product productUpdates = new Product();
        productUpdates.setName("New Name");

        when(productService.getProductById(anyLong())).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/products/1").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(productUpdates)))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    public void testDeleteProduct_whenProductExists() throws Exception {
        when(productService.getProductById(1L)).thenReturn(Optional.of(new Product()));

        mockMvc.perform(delete("/api/products/1").with(csrf()))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    public void testDeleteProduct_whenProductDoesNotExist() throws Exception {
        when(productService.getProductById(anyLong())).thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/products/1").with(csrf()))
                .andExpect(status().isNotFound());
    }
}
