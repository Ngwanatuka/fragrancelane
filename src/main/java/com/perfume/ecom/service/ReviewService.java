package com.perfume.ecom.service;

import com.perfume.ecom.entity.Product;
import com.perfume.ecom.entity.Review;
import com.perfume.ecom.entity.User;
import com.perfume.ecom.repository.ProductRepository;
import com.perfume.ecom.repository.ReviewRepository;
import com.perfume.ecom.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public Review addReview(Long userId, Long productId, Integer rating, String comment) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        Review review = new Review();
        review.setUser(user);
        review.setProduct(product);
        review.setRating(rating);
        review.setComment(comment);
        review.setCreatedDate(LocalDateTime.now());

        return reviewRepository.save(review);
    }

    public List<Review> getReviewsForProduct(Long productId) {
        return reviewRepository.findByProductId(productId);
    }

    public Map<Long, Map<String, Object>> getReviewSummaries() {
        Map<Long, Map<String, Object>> result = new HashMap<>();
        for (Object[] row : reviewRepository.findReviewSummaries()) {
            Long productId = ((Number) row[0]).longValue();
            double average = row[1] != null ? Math.round(((Number) row[1]).doubleValue() * 10.0) / 10.0 : 0.0;
            long count = row[2] != null ? ((Number) row[2]).longValue() : 0L;
            Map<String, Object> stats = new HashMap<>();
            stats.put("average", average);
            stats.put("count", count);
            result.put(productId, stats);
        }
        return result;
    }
}
