package com.example.campusmarket.review;

public record ReviewView(long id, long orderId, long reviewerId, long targetId,
                         int rating, String comment, long createdAt) {

    public static ReviewView from(Review review) {
        return new ReviewView(review.getId(), review.getOrderId(), review.getReviewerId(),
                review.getTargetId(), review.getRating(), review.getComment(),
                review.getCreatedAt().toEpochMilli());
    }
}
