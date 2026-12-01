package com.example.campusmarket.order;

/**
 * 订单状态。CREATED（买家下单）→ CONFIRMED（卖家确认）→ COMPLETED（买家确认收货）；
 * CREATED / CONFIRMED 均可取消，终态不可再变更。
 */
public enum OrderStatus {
    CREATED,
    CONFIRMED,
    COMPLETED,
    CANCELLED
}
