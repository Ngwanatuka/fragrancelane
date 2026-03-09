package com.perfume.ecom.service;

import com.perfume.ecom.entity.Product;
import com.perfume.ecom.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public Page<Product> getAllProducts(Pageable pageable) {
        return productRepository.findByActiveTrue(pageable);
    }

    public Page<Product> getAllProductsAllStates(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    public Page<Product> getSeasonalProducts(Pageable pageable) {
        return productRepository.findBySeasonalTrueAndActiveTrue(pageable);
    }

    public Page<Product> getProductsBySeason(String seasonName, Pageable pageable) {
        if (seasonName == null || seasonName.isEmpty()) {
            return Page.empty();
        }
        try {
            if ("autumn".equalsIgnoreCase(seasonName)) {
                List<com.perfume.ecom.entity.Season> seasons = List.of(
                        com.perfume.ecom.entity.Season.FALL,
                        com.perfume.ecom.entity.Season.WINTER);
                return productRepository.findBySeasonInAndActiveTrue(seasons, pageable);
            } else {
                com.perfume.ecom.entity.Season season = com.perfume.ecom.entity.Season
                        .valueOf(seasonName.toUpperCase());
                return productRepository.findBySeasonAndActiveTrue(season, pageable);
            }
        } catch (IllegalArgumentException e) {
            return Page.empty();
        }
    }

    public Page<Product> getSeasonalProductsByCategory(String categoryName, Pageable pageable) {
        return productRepository.findByCategoryNameIgnoreCaseAndSeasonalTrueAndActiveTrue(categoryName, pageable);
    }

    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    public Page<Product> getProductsByCategory(Long categoryId, Pageable pageable) {
        return productRepository.findByCategoryId(categoryId, pageable);
    }

    public Page<Product> getProductsByCategoryName(String categoryName, Pageable pageable) {
        return productRepository.findByCategoryNameIgnoreCaseAndActiveTrue(categoryName, pageable);
    }

    public Page<Product> searchProducts(String query, Pageable pageable) {
        return productRepository.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(query, query,
                pageable);
    }

    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }

    public void deleteProduct(Long id) {
        // Soft delete: Mark as inactive instead of deleting from DB to preserve order
        // history
        productRepository.findById(id).ifPresent(product -> {
            product.setActive(false);
            productRepository.save(product);
        });
    }
}
