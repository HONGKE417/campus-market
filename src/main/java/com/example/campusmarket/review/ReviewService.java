package com.example.campusmarket.review;

import com.example.campusmarket.common.BusinessException;
import com.example.campusmarket.common.ErrorCode;
import com.example.campusmarket.order.OrderRepository;
import com.example.campusmarket.order.OrderStatus;
import com.example.campusmarket.order.TradeOrder;
import com.example.campusmarket.user.CreditPolicy;
import com.example.campusmarket.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 评价规则：只有买家在订单完成后可以评价卖家一次，评分 1-5；
 * 评分对卖家信用分的影响为 (rating - 3)，即 3 分不加不减。
 */
@Service
public class ReviewService {

    private final ReviewRepository reviews;
    private final OrderRepository orders;

    public ReviewService(ReviewRepository reviews, OrderRepository orders) {
        this.reviews = reviews;
        this.orders = orders;
    }

    @Transactional
    public ReviewView create(User reviewer, long orderId, int rating, String comment) {
        if (rating < 1 || rating > 5) {
            throw new BusinessException(ErrorCode.INVALID_PARAM, "评分必须在 1-5 之间");
        }
        TradeOrder order = orders.findById(orderId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "订单不存在"));
        if (order.getStatus() != OrderStatus.COMPLETED) {
            throw new BusinessException(ErrorCode.CONFLICT, "订单完成后才能评价");
        }
        if (!order.getBuyer().getId().equals(reviewer.getId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "只有买家可以评价卖家");
        }
        if (reviews.existsByOrderIdAndReviewerId(orderId, reviewer.getId())) {
            throw new BusinessException(ErrorCode.CONFLICT, "该订单已经评价过");
        }
        Review review = reviews.save(new Review(orderId, reviewer.getId(),
                order.getSeller().getId(), rating, comment));
        order.getSeller().adjustCredit(CreditPolicy.deltaForReview(rating));
        return ReviewView.from(review);
    }

    @Transactional(readOnly = true)
    public List<ReviewView> ofUser(long userId) {
        return reviews.findByTargetIdOrderByCreatedAtDesc(userId).stream()
                .map(ReviewView::from)
                .toList();
    }
}
