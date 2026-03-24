package com.perfume.ecom.repository;

import com.perfume.ecom.entity.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface WishlistRepository extends JpaRepository<Wishlist, Long> {
    Optional<Wishlist> findByUserId(Long userId);

    @Modifying
    @Query(value = "DELETE FROM wishlist_items WHERE product_id = :productId", nativeQuery = true)
    void deleteProductFromAllWishlists(Long productId);
}
