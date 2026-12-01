package com.example.campusmarket.order;

import com.example.campusmarket.common.BusinessException;
import com.example.campusmarket.common.ErrorCode;
import com.example.campusmarket.item.Item;
import com.example.campusmarket.item.ItemRepository;
import com.example.campusmarket.item.ItemStatus;
import com.example.campusmarket.user.CreditPolicy;
import com.example.campusmarket.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 交易流程。关键点：
 * 1) 下单前用 SELECT ... FOR UPDATE 锁住商品行，防止超卖；
 * 2) 状态变更一律经过 OrderStatusMachine，避免出现非法中间态；
 * 3) 信用分只在“完成交易”和“主动取消”两个动作上调整。
 */
@Service
public class OrderService {

    private final OrderRepository orders;
    private final ItemRepository items;

    public OrderService(OrderRepository orders, ItemRepository items) {
        this.orders = orders;
        this.items = items;
    }

    @Transactional
    public OrderView create(User buyer, long itemId) {
        Item item = items.findByIdForUpdate(itemId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "商品不存在"));
        if (item.getStatus() != ItemStatus.ON_SALE) {
            throw new BusinessException(ErrorCode.CONFLICT, "商品已被预订或售出");
        }
        if (item.getSeller().getId().equals(buyer.getId())) {
            throw new BusinessException(ErrorCode.CONFLICT, "不能购买自己发布的商品");
        }
        item.setStatus(ItemStatus.RESERVED);
        item.touch();
        TradeOrder order = new TradeOrder(item, buyer, item.getSeller(), item.getPriceCents());
        return OrderView.from(orders.save(order));
    }

    @Transactional
    public OrderView confirm(User seller, long orderId) {
        TradeOrder order = requireOrder(orderId);
        if (!order.getSeller().getId().equals(seller.getId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "只有卖家可以确认订单");
        }
        order.transitTo(OrderStatus.CONFIRMED);
        return OrderView.from(order);
    }

    @Transactional
    public OrderView complete(User buyer, long orderId) {
        TradeOrder order = requireOrder(orderId);
        if (!order.getBuyer().getId().equals(buyer.getId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "只有买家可以确认收货");
        }
        order.transitTo(OrderStatus.COMPLETED);
        Item item = order.getItem();
        item.setStatus(ItemStatus.SOLD);
        item.touch();
        order.getSeller().adjustCredit(CreditPolicy.deltaForCompletedDeal());
        order.getBuyer().adjustCredit(CreditPolicy.deltaForCompletedDeal());
        return OrderView.from(order);
    }

    @Transactional
    public OrderView cancel(User actor, long orderId, String reason) {
        TradeOrder order = requireOrder(orderId);
        boolean isBuyer = order.getBuyer().getId().equals(actor.getId());
        boolean isSeller = order.getSeller().getId().equals(actor.getId());
        if (!isBuyer && !isSeller) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "只有交易双方可以取消订单");
        }
        order.transitTo(OrderStatus.CANCELLED);
        order.setCancelReason(reason);
        Item item = order.getItem();
        if (item.getStatus() == ItemStatus.RESERVED) {
            item.setStatus(ItemStatus.ON_SALE);
            item.touch();
        }
        User cancellingParty = isBuyer ? order.getBuyer() : order.getSeller();
        cancellingParty.adjustCredit(CreditPolicy.deltaForCancelledByActor());
        return OrderView.from(order);
    }

    @Transactional(readOnly = true)
    public List<OrderView> mine(User user) {
        return orders.findByBuyerIdOrSellerIdOrderByCreatedAtDesc(user.getId(), user.getId())
                .stream()
                .map(OrderView::from)
                .toList();
    }

    private TradeOrder requireOrder(long orderId) {
        return orders.findById(orderId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "订单不存在"));
    }
}
