package com.perfume.ecom.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String brand;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(length = 2000)
    private String description;

    private String imageUrl;

    // Storing scent notes as a JSON string or simpler comma-separated values for
    // now.
    // Example: {"top": ["Lemon"], "heart": ["Rose"], "base": ["Musk"]}
    @Column(columnDefinition = "TEXT")
    private String scentNotes;

    private Integer stockQuantity;

    private boolean active = true;
    private boolean seasonal = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "season")
    private Season season;

    @Enumerated(EnumType.STRING)
    @Column(name = "time_of_day")
    private TimeOfDay timeOfDay;

    @Column(name = "fragrance_type")
    private String fragranceType; // e.g., "Eau de Parfum", "Eau de Toilette"

    // Performance metrics
    @Column(name = "longevity")
    private String longevity;

    @Column(name = "sillage")
    private String sillage;

    // Marketing and product details
    @Column(columnDefinition = "TEXT")
    private String mainAccords;

    @Column(columnDefinition = "TEXT")
    private String bestOccasions;

    @Column(columnDefinition = "TEXT")
    private String whyYouLoveIt;

    @Column(columnDefinition = "TEXT")
    private String tags;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;
}
