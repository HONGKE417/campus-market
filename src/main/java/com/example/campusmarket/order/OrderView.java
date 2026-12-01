package com.example.campusmarket.order;

public record OrderView(long id, long itemId, String itemTitle, long buyerId, String buyerNickname,
                        long sellerId, String sellerNickname, long priceCents, String status,
                        String cancelReason, long createdAt, long updatedAt) {

    public static OrderView from(TradeOrder order) {
        return new OrderView(order.getId(), order.getItem().getId(), order.getItem().getTitle(),
                order.getBuyer().getId(), order.getBuyer().getNickname(),
                order.getSeller().getId(), order.getSeller().getNickname(),
                order.getPriceCents(), order.getStatus().name(), order.getCancelReason(),
                order.getCreatedAt().toEpochMilli(), order.getUpdatedAt().toEpochMilli());
    }
}
