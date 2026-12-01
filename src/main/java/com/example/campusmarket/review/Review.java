package com.example.campusmarket.review;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;

/**
 * 交易评价。只保存外键 id，不建实体关联，便于统计查询与后续拆分服务。
 */
@Entity
@Table(name = "reviews", uniqueConstraints = @UniqueConstraint(columnNames = {"order_id", "reviewer_id"}))
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id", nullable = false)
    private long orderId;

    @Column(name = "reviewer_id", nullable = false)
    private long reviewerId;

    @Column(name = "target_id", nullable = false)
    private long targetId;

    @Column(nullable = false)
    private int rating;

    @Column(length = 300)
    private String comment;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected Review() {
        // JPA
    }

    public Review(long orderId, long reviewerId, long targetId, int rating, String comment) {
        this.orderId = orderId;
        this.reviewerId = reviewerId;
        this.targetId = targetId;
        this.rating = rating;
        this.comment = comment;
    }

    public Long getId() {
        return id;
    }

    public long getOrderId() {
        return orderId;
    }

    public long getReviewerId() {
        return reviewerId;
    }

    public long getTargetId() {
        return targetId;
    }

    public int getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
