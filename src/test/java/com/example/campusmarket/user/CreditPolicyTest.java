package com.example.campusmarket.user;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * CreditPolicy 的验收用例。
 *
 * <p>这些用例由 AI 生成，用来校验本人实现是否符合规则。
 * 实现完成后，请删除每个 @Test 方法上的 @Disabled 行，再运行
 * {@code .\mvnw.cmd -Dtest=CreditPolicyTest test}。</p>
 */
class CreditPolicyTest {

    @Test
    @Disabled("实现 CreditPolicy 后删除本行")
    void completedDealGivesTwoPoints() {
        assertEquals(2, CreditPolicy.deltaForCompletedDeal());
    }

    @Test
    @Disabled("实现 CreditPolicy 后删除本行")
    void cancelPenaltyIsMinusOne() {
        assertEquals(-1, CreditPolicy.deltaForCancelledByActor());
    }

    @Test
    @Disabled("实现 CreditPolicy 后删除本行")
    void reviewDeltaMapsRatingToScore() {
        assertEquals(2, CreditPolicy.deltaForReview(5));
        assertEquals(0, CreditPolicy.deltaForReview(3));
        assertEquals(-2, CreditPolicy.deltaForReview(1));
    }

    @Test
    @Disabled("实现 CreditPolicy 后删除本行")
    void invalidRatingIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> CreditPolicy.deltaForReview(0));
        assertThrows(IllegalArgumentException.class, () -> CreditPolicy.deltaForReview(6));
    }

    @Test
    @Disabled("实现 CreditPolicy 后删除本行")
    void scoreNeverEscapesBounds() {
        assertEquals(150, CreditPolicy.apply(149, 2));
        assertEquals(0, CreditPolicy.apply(1, -5));
        assertEquals(150, CreditPolicy.apply(150, 1));
    }

    @Test
    @Disabled("实现 CreditPolicy 后删除本行")
    void creditLevelUsesThresholds() {
        assertEquals("优秀", CreditPolicy.creditLevel(120));
        assertEquals("良好", CreditPolicy.creditLevel(119));
        assertEquals("良好", CreditPolicy.creditLevel(100));
        assertEquals("一般", CreditPolicy.creditLevel(99));
        assertEquals("一般", CreditPolicy.creditLevel(80));
        assertEquals("较差", CreditPolicy.creditLevel(79));
    }
}
