package com.perfume.ecom.repository;

import com.perfume.ecom.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
        Page<Product> findByCategoryId(Long categoryId, Pageable pageable);

        // Example: simple search by name only
        Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);

        Page<Product> findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String name, String description,
                        Pageable pageable);

        // Advanced filtering can be done via Specifications or custom query.
        // Here is a simple JPQL example for price range.
        @Query("SELECT p FROM Product p WHERE p.price BETWEEN :minPrice AND :maxPrice")
        Page<Product> findByPriceRange(@Param("minPrice") BigDecimal minPrice, @Param("maxPrice") BigDecimal maxPrice,
                        Pageable pageable);

        Page<Product> findByScentNotesContainingIgnoreCase(String scentNote, Pageable pageable);

        Page<Product> findBySeasonalTrueAndActiveTrue(Pageable pageable);

        Page<Product> findByActiveTrue(Pageable pageable);

        Page<Product> findByCategoryNameIgnoreCaseAndSeasonalTrueAndActiveTrue(String categoryName, Pageable pageable);

        Page<Product> findByCategoryNameIgnoreCaseAndActiveTrue(String categoryName, Pageable pageable);

        Page<Product> findBySeasonAndActiveTrue(com.perfume.ecom.entity.Season season, Pageable pageable);

        Page<Product> findBySeasonInAndActiveTrue(List<com.perfume.ecom.entity.Season> seasons, Pageable pageable);
}
