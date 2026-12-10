package com.perfume.ecom.controller;

import com.perfume.ecom.entity.Review;
import com.perfume.ecom.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    public Review addReview(@RequestParam Long userId,
            @RequestParam Long productId,
            @RequestBody Map<String, Object> payload) {
        Integer rating = (Integer) payload.get("rating");
        String comment = (String) payload.get("comment");
        return reviewService.addReview(userId, productId, rating, comment);
    }

    @GetMapping("/product/{productId}")
    public List<Review> getProductReviews(@PathVariable Long productId) {
        return reviewService.getReviewsForProduct(productId);
    }

    @GetMapping("/summary")
    public Map<Long, Map<String, Object>> getReviewSummaries() {
        return reviewService.getReviewSummaries();
    }
}
