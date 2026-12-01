package com.example.campusmarket.user;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * CreditPolicy 的验收用例（AI 生成，本人负责运行验证）。
 * 6 个用例全部通过，说明信用分规则实现正确。
 */
class CreditPolicyTest {

    @Test
    void completedDealGivesTwoPoints() {
        assertEquals(2, CreditPolicy.deltaForCompletedDeal());
    }

    @Test
    void cancelPenaltyIsMinusOne() {
        assertEquals(-1, CreditPolicy.deltaForCancelledByActor());
    }

    @Test
    void reviewDeltaMapsRatingToScore() {
        assertEquals(2, CreditPolicy.deltaForReview(5));
        assertEquals(0, CreditPolicy.deltaForReview(3));
        assertEquals(-2, CreditPolicy.deltaForReview(1));
    }

    @Test
    void invalidRatingIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> CreditPolicy.deltaForReview(0));
        assertThrows(IllegalArgumentException.class, () -> CreditPolicy.deltaForReview(6));
    }

    @Test
    void scoreNeverEscapesBounds() {
        assertEquals(150, CreditPolicy.apply(149, 2));
        assertEquals(0, CreditPolicy.apply(1, -5));
        assertEquals(150, CreditPolicy.apply(150, 1));
    }

    @Test
    void scoreClampsBeforeNarrowingLargeSums() {
        assertEquals(150, CreditPolicy.apply(100, Integer.MAX_VALUE));
        assertEquals(0, CreditPolicy.apply(Integer.MIN_VALUE, -1));
    }

    @Test
    void creditLevelUsesThresholds() {
        assertEquals("优秀", CreditPolicy.creditLevel(120));
        assertEquals("良好", CreditPolicy.creditLevel(119));
        assertEquals("良好", CreditPolicy.creditLevel(100));
        assertEquals("一般", CreditPolicy.creditLevel(99));
        assertEquals("一般", CreditPolicy.creditLevel(80));
        assertEquals("较差", CreditPolicy.creditLevel(79));
    }
}
