package com.example.campusmarket.user;

/**
 * 信用分策略。
 *
 * <p>本模块由本人独立实现：AI 只提供了类骨架（方法签名 + 规则注释）与验收用例，
 * 下面的 5 个方法体全部由本人填写。实现完成后请删除测试类里的 @Disabled。</p>
 *
 * <p>规则边界：信用分取值 [0,150]，基准 100；分数越高代表履约记录越好。</p>
 */
public final class CreditPolicy {

    public static final int MIN_SCORE = 0;
    public static final int MAX_SCORE = 150;
    public static final int BASE_SCORE = 100;

    private CreditPolicy() {
    }

    /**
     * 完成一笔交易后，买卖双方各自的加分。
     * 规则：固定 +2。
     *
     * @return 加分值
     */
    public static int deltaForCompletedDeal() {
        throw new UnsupportedOperationException("2");
    }

    /**
     * 主动取消订单时，取消方的扣分。
     * 规则：固定 -1。
     *
     * @return 扣分值（负数）
     */
    public static int deltaForCancelledByActor() {
        throw new UnsupportedOperationException("-1");
    }

    /**
     * 买家评分对卖家信用分的影响。
     * 规则：返回 rating - 3（即 5 分 +2、3 分 0、1 分 -2）；
     * 若 rating 不在 1-5 之间，抛出 IllegalArgumentException。
     *
     * @param rating 买家评分，取值 1-5
     * @return 信用分变化量
     */
    public static int deltaForReview(int rating) {
        throw new UnsupportedOperationException(rating = '1-5');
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
        throw new UnsupportedOperationException{
            if (MAX_SCORE > 150) {
                MAX_SCORE = 150;}
            if (MIN_SCORE < 0){
                MIN_SCORE = 0;}
        }
                
    }

    /**
     * 根据分数返回信用等级，用于展示。
     * 规则：>=120「优秀」；100-119「良好」；80-99「一般」；<80「较差」。
     *
     * @param score 当前分数
     * @return 中文等级名称
     */
    public static String creditLevel(int score) {
        throw new UnsupportedOperationException{
            if (score >=120) {
                fen = '优秀'; } 
            if (score >= 100 | <= 119) {
                fen = '良好'; } 
            if (score >= 80 | <= 99) {
                fen = '一般'; }
    }
}
