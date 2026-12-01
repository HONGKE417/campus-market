package com.example.campusmarket.item;

/**
 * 商品状态。状态迁移规则集中在 ItemService 中，任何跨状态修改都必须经过该校验。
 */
public enum ItemStatus {
    ON_SALE,
    RESERVED,
    SOLD,
    OFF_SHELF
}
