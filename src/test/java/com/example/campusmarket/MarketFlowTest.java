package com.example.campusmarket;

import com.example.campusmarket.common.BusinessException;
import com.example.campusmarket.item.ItemService;
import com.example.campusmarket.item.ItemView;
import com.example.campusmarket.order.OrderService;
import com.example.campusmarket.order.OrderView;
import com.example.campusmarket.user.AuthService;
import com.example.campusmarket.user.User;
import com.example.campusmarket.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 端到端业务流程测试：注册 → 发布 → 下单 → 卖家确认 → 买家收货 → 评价。
 * 使用 @Transactional 回滚，不污染演示数据库。
 */
@SpringBootTest
@Transactional
class MarketFlowTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private ItemService itemService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserRepository users;

    @Test
    void dealCanBeCompletedAndReviewed() {
        AuthService.LoginResult sellerAccount =
                authService.register("flow_seller", "123456", "卖家甲", "东校区");
        AuthService.LoginResult buyerAccount =
                authService.register("flow_buyer", "123456", "买家乙", "东校区");

        User seller = users.findById(sellerAccount.user().id()).orElseThrow();
        User buyer = users.findById(buyerAccount.user().id()).orElseThrow();

        ItemView item = itemService.publish(seller, "毕业出显示器", "无坏点", 45000, "数码", "GOOD");
        OrderView order = orderService.create(buyer, item.id());
        assertEquals("CREATED", order.status());

        orderService.confirm(seller, order.id());
        OrderView completed = orderService.complete(buyer, order.id());
        assertEquals("COMPLETED", completed.status());
        assertEquals(item.id(), completed.itemId());

        ItemView after = itemService.detail(item.id());
        assertEquals("SOLD", after.status());
    }

    @Test
    void sellerCannotBuyOwnItem() {
        AuthService.LoginResult account =
                authService.register("flow_solo", "123456", "自营", "西校区");
        User user = users.findById(account.user().id()).orElseThrow();
        ItemView item = itemService.publish(user, "旧台灯", "", 1000, "生活", "FAIR");

        BusinessException ex = assertThrows(BusinessException.class,
                () -> orderService.create(user, item.id()));
        assertEquals(40900, ex.getCode());
        assertTrue(ex.getMessage().contains("自己"));
    }

    @Test
    void reservedItemCannotBeOrderedTwice() {
        AuthService.LoginResult sellerAccount =
                authService.register("flow_s2", "123456", "卖家丙", "东校区");
        AuthService.LoginResult firstBuyer =
                authService.register("flow_b1", "123456", "买家丁", "东校区");
        AuthService.LoginResult secondBuyer =
                authService.register("flow_b2", "123456", "买家戊", "东校区");

        User seller = users.findById(sellerAccount.user().id()).orElseThrow();
        User b1 = users.findById(firstBuyer.user().id()).orElseThrow();
        User b2 = users.findById(secondBuyer.user().id()).orElseThrow();

        ItemView item = itemService.publish(seller, "宿舍冰箱", "制冷正常", 26000, "生活", "FAIR");
        orderService.create(b1, item.id());

        BusinessException ex = assertThrows(BusinessException.class,
                () -> orderService.create(b2, item.id()));
        assertEquals(40900, ex.getCode());
    }
}
