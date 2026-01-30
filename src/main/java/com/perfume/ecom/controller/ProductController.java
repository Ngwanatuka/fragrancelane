package com.perfume.ecom.controller;

import com.perfume.ecom.entity.Product;
import com.perfume.ecom.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public ResponseEntity<Page<Product>> getAllProducts(@RequestParam(required = false) String search,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String categoryName,
            @RequestParam(required = false, defaultValue = "false") boolean seasonal,
            Pageable pageable) {
        if (search != null && !search.isEmpty()) {
            return ResponseEntity.ok(productService.searchProducts(search, pageable));
        }
        if (seasonal && categoryName != null && !categoryName.isEmpty()) {
            return ResponseEntity.ok(productService.getSeasonalProductsByCategory(categoryName, pageable));
        }
        if (categoryId != null) {
            return ResponseEntity.ok(productService.getProductsByCategory(categoryId, pageable));
        }
        if (seasonal) {
            return ResponseEntity.ok(productService.getSeasonalProducts(pageable));
        }
        return ResponseEntity.ok(productService.getAllProducts(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        return productService.getProductById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Admin endpoints could go here or in AdminController
    @PostMapping
    public Product createProduct(@RequestBody Product product) {
        return productService.saveProduct(product);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @RequestBody Product productUpdates) {
        return productService.getProductById(id)
                .map(existingProduct -> {
                    // Update fields - for booleans, always update since they can't be null
                    existingProduct.setActive(productUpdates.isActive());
                    existingProduct.setSeasonal(productUpdates.isSeasonal());

                    // Update other fields only if provided
                    if (productUpdates.getName() != null) {
                        existingProduct.setName(productUpdates.getName());
                    }
                    if (productUpdates.getBrand() != null) {
                        existingProduct.setBrand(productUpdates.getBrand());
                    }
                    if (productUpdates.getPrice() != null) {
                        existingProduct.setPrice(productUpdates.getPrice());
                    }
                    if (productUpdates.getDescription() != null) {
                        existingProduct.setDescription(productUpdates.getDescription());
                    }
                    if (productUpdates.getImageUrl() != null) {
                        existingProduct.setImageUrl(productUpdates.getImageUrl());
                    }
                    if (productUpdates.getScentNotes() != null) {
                        existingProduct.setScentNotes(productUpdates.getScentNotes());
                    }
                    if (productUpdates.getCategory() != null) {
                        existingProduct.setCategory(productUpdates.getCategory());
                    }
                    if (productUpdates.getStockQuantity() != null) {
                        existingProduct.setStockQuantity(productUpdates.getStockQuantity());
                    }
                    Product updated = productService.saveProduct(existingProduct);
                    return ResponseEntity.ok(updated);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        return productService.getProductById(id)
                .map(product -> {
                    productService.deleteProduct(id);
                    return ResponseEntity.ok().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
