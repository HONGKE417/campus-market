package com.example.campusmarket.item;

/**
 * 商品对外视图。时间统一用 epoch 毫秒，避免前后端时区不一致。
 */
public record ItemView(long id, String title, String description, long priceCents,
                       String category, String conditionGrade, String status,
                       long sellerId, String sellerNickname, int sellerCredit,
                       int viewCount, long createdAt, long updatedAt) {

    public static ItemView from(Item item) {
        return new ItemView(item.getId(), item.getTitle(), item.getDescription(), item.getPriceCents(),
                item.getCategory(), item.getConditionGrade(), item.getStatus().name(),
                item.getSeller().getId(), item.getSeller().getNickname(), item.getSeller().getCreditScore(),
                item.getViewCount(), item.getCreatedAt().toEpochMilli(), item.getUpdatedAt().toEpochMilli());
    }
}
