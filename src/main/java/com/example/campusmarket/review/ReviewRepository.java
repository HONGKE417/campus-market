package com.example.campusmarket.review;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    boolean existsByOrderIdAndReviewerId(long orderId, long reviewerId);

    List<Review> findByTargetIdOrderByCreatedAtDesc(long targetId);

    List<Review> findByOrderId(long orderId);
}
