package com.perfume.ecom.controller;

import com.perfume.ecom.entity.Product;
import com.perfume.ecom.entity.Review;
import com.perfume.ecom.entity.User;
import com.perfume.ecom.repository.ProductRepository;
import com.perfume.ecom.repository.ReviewRepository;
import com.perfume.ecom.repository.UserRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @GetMapping("/product/{productId}")
    public List<Review> getProductReviews(@PathVariable Long productId) {
        return reviewRepository.findByProductId(productId);
    }

    @PostMapping("/add")
    public Review addReview(@RequestBody AddReviewRequest request) {
        Product product = productRepository.findById(request.getProductId()).orElseThrow();
        User user = userRepository.findById(request.getUserId()).orElseThrow();

        Review review = new Review();
        review.setProduct(product);
        review.setUser(user);
        review.setRating(request.getRating());
        review.setComment(request.getComment());
        review.setCreatedDate(LocalDateTime.now());

        return reviewRepository.save(review);
    }

    @Data
    static class AddReviewRequest {
        private Long userId;
        private Long productId;
        private Integer rating;
        private String comment;
    }
}
