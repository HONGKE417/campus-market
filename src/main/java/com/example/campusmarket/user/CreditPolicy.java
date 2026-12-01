package com.example.campusmarket.user;

/**
 * 信用分策略。
 *
 * <p>本人在 GitHub 网页端提交初稿（9cbda62），AI 协助完成可运行实现、业务接入与回归修复。
 * 信用分取值 [0,150]，基准 100。</p>
 */
public final class CreditPolicy {

    public static final int MIN_SCORE = 0;
    public static final int MAX_SCORE = 150;
    public static final int BASE_SCORE = 100;

    private CreditPolicy() {
    }

    /**
     * 完成一笔交易后，买卖双方各自的加分。规则：固定 +2。
     *
     * @return 加分值
     */
    public static int deltaForCompletedDeal() {
        return 2;
    }

    /**
     * 主动取消订单时，取消方的扣分。规则：固定 -1。
     *
     * @return 扣分值（负数）
     */
    public static int deltaForCancelledByActor() {
        return -1;
    }

    /**
     * 买家评分对卖家信用分的影响：返回 rating - 3（5 分 +2、3 分 0、1 分 -2）。
     * rating 不在 1-5 之间时抛出 IllegalArgumentException。
     *
     * @param rating 买家评分，取值 1-5
     * @return 信用分变化量
     */
    public static int deltaForReview(int rating) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("评分必须在 1-5 之间");
        }
        return rating - 3;
    }

    /**
     * 把一次变化应用到当前分数，并把结果限制在 [MIN_SCORE, MAX_SCORE] 内。
     * 例如 149 + 2 应得到 150；1 - 5 应得到 0。
     *
     * @param currentScore 当前分数
     * @param delta        变化量，可为负
     * @return 应用后的分数
     */
    public static int apply(int currentScore, int delta) {
        long next = (long) currentScore + delta;
        if (next < MIN_SCORE) {
            return MIN_SCORE;
        }
        if (next > MAX_SCORE) {
            return MAX_SCORE;
        }
        return (int) next;
    }

    /**
     * 根据分数返回信用等级，用于展示。
     * 规则：&gt;=120「优秀」；100-119「良好」；80-99「一般」；&lt;80「较差」。
     *
     * @param score 当前分数
     * @return 中文等级名称
     */
    public static String creditLevel(int score) {
        if (score >= 120) {
            return "优秀";
        }
        if (score >= 100) {
            return "良好";
        }
        if (score >= 80) {
            return "一般";
        }
        return "较差";
    }
}
