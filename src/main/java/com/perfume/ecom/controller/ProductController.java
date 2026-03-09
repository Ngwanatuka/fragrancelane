package com.perfume.ecom.controller;

import com.perfume.ecom.entity.Product;
import com.perfume.ecom.repository.CategoryRepository;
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
    private final CategoryRepository categoryRepository;

    @GetMapping
    public ResponseEntity<Page<Product>> getAllProducts(@RequestParam(required = false) String search,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String categoryName,
            @RequestParam(required = false) String season,
            @RequestParam(required = false, defaultValue = "false") boolean seasonal,
            @RequestParam(required = false, defaultValue = "false") boolean includeInactive,
            Pageable pageable) {
        if (search != null && !search.isEmpty()) {
            return ResponseEntity.ok(productService.searchProducts(search, pageable));
        }
        if (season != null && !season.isEmpty()) {
            return ResponseEntity.ok(productService.getProductsBySeason(season, pageable));
        }
        if (categoryName != null && !categoryName.isEmpty()) {
            if (seasonal) {
                return ResponseEntity.ok(productService.getSeasonalProductsByCategory(categoryName, pageable));
            } else {
                return ResponseEntity.ok(productService.getProductsByCategoryName(categoryName, pageable));
            }
        }
        if (categoryId != null) {
            return ResponseEntity.ok(productService.getProductsByCategory(categoryId, pageable));
        }
        if (seasonal) {
            return ResponseEntity.ok(productService.getSeasonalProducts(pageable));
        }
        if (includeInactive) {
            return ResponseEntity.ok(productService.getAllProductsAllStates(pageable));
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
    public ResponseEntity<Product> updateProduct(@PathVariable Long id,
            @RequestBody java.util.Map<String, Object> updates) {
        return productService.getProductById(id)
                .map(existingProduct -> {
                    // Update fields only if present in the map
                    if (updates.containsKey("active")) {
                        existingProduct.setActive((Boolean) updates.get("active"));
                    }
                    if (updates.containsKey("seasonal")) {
                        existingProduct.setSeasonal((Boolean) updates.get("seasonal"));
                    }
                    if (updates.containsKey("name")) {
                        existingProduct.setName((String) updates.get("name"));
                    }
                    if (updates.containsKey("brand")) {
                        existingProduct.setBrand((String) updates.get("brand"));
                    }
                    if (updates.containsKey("price")) {
                        Object priceObj = updates.get("price");
                        if (priceObj instanceof Number) {
                            existingProduct.setPrice(java.math.BigDecimal.valueOf(((Number) priceObj).doubleValue()));
                        }
                    }
                    if (updates.containsKey("description")) {
                        existingProduct.setDescription((String) updates.get("description"));
                    }
                    if (updates.containsKey("imageUrl")) {
                        existingProduct.setImageUrl((String) updates.get("imageUrl"));
                    }
                    if (updates.containsKey("scentNotes")) {
                        existingProduct.setScentNotes((String) updates.get("scentNotes"));
                    }
                    // Handle category update if needed - this assumes category object or ID is
                    // passed
                    if (updates.containsKey("category")) {
                        Object categoryObj = updates.get("category");
                        if (categoryObj instanceof java.util.Map) {
                            java.util.Map<?, ?> catMap = (java.util.Map<?, ?>) categoryObj;
                            if (catMap.containsKey("id")) {
                                Object idObj = catMap.get("id");
                                if (idObj instanceof Number) {
                                    Long catId = ((Number) idObj).longValue();
                                    categoryRepository.findById(catId)
                                            .ifPresent(existingProduct::setCategory);
                                }
                            }
                        } else if (categoryObj instanceof Number) {
                            Long catId = ((Number) categoryObj).longValue();
                            categoryRepository.findById(catId)
                                    .ifPresent(existingProduct::setCategory);
                        }
                    }

                    if (updates.containsKey("stockQuantity")) {
                        existingProduct.setStockQuantity((Integer) updates.get("stockQuantity"));
                    }

                    if (updates.containsKey("season")) {
                        String seasonStr = (String) updates.get("season");
                        if (seasonStr != null && !seasonStr.isEmpty()) {
                            try {
                                existingProduct.setSeason(com.perfume.ecom.entity.Season.valueOf(seasonStr));
                            } catch (IllegalArgumentException e) {
                                // Ignore invalid value or handle error
                            }
                        } else {
                            existingProduct.setSeason(null);
                        }
                    }

                    if (updates.containsKey("timeOfDay")) {
                        String timeOfDayStr = (String) updates.get("timeOfDay");
                        if (timeOfDayStr != null && !timeOfDayStr.isEmpty()) {
                            try {
                                existingProduct.setTimeOfDay(com.perfume.ecom.entity.TimeOfDay.valueOf(timeOfDayStr));
                            } catch (IllegalArgumentException e) {
                                // Ignore invalid
                            }
                        } else {
                            existingProduct.setTimeOfDay(null);
                        }
                    }

                    if (updates.containsKey("fragranceType")) {
                        existingProduct.setFragranceType((String) updates.get("fragranceType"));
                    }
                    if (updates.containsKey("longevity")) {
                        existingProduct.setLongevity((String) updates.get("longevity"));
                    }
                    if (updates.containsKey("sillage")) {
                        existingProduct.setSillage((String) updates.get("sillage"));
                    }
                    if (updates.containsKey("mainAccords")) {
                        existingProduct.setMainAccords((String) updates.get("mainAccords"));
                    }
                    if (updates.containsKey("bestOccasions")) {
                        existingProduct.setBestOccasions((String) updates.get("bestOccasions"));
                    }
                    if (updates.containsKey("whyYouLoveIt")) {
                        existingProduct.setWhyYouLoveIt((String) updates.get("whyYouLoveIt"));
                    }
                    if (updates.containsKey("tags")) {
                        existingProduct.setTags((String) updates.get("tags"));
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
