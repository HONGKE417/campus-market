package com.example.campusmarket;

import com.example.campusmarket.common.BusinessException;
import com.example.campusmarket.item.ItemService;
import com.example.campusmarket.item.ItemView;
import com.example.campusmarket.order.OrderService;
import com.example.campusmarket.order.OrderView;
import com.example.campusmarket.user.AuthService;
import com.example.campusmarket.user.CreditPolicy;
import com.example.campusmarket.user.User;
import com.example.campusmarket.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 在独立的内存数据库中验证交易流程和事务提交后的状态。
 */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:market-flow;DB_CLOSE_DELAY=-1")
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
    void registrationDefaultsToHayangCampusAndPreservesExplicitCampus() {
        long newAccount = authService.register("hayang_user", "123456", "晓星同学", null).user().id();
        assertEquals(User.DEFAULT_CAMPUS, users.findById(newAccount).orElseThrow().getCampus());

        AuthService.LoginResult legacy = authService.register("legacy_user", "123456", "旧账号", "原校区");
        assertEquals("原校区", legacy.user().campus());
    }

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

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void cancellationPersistsPenaltyForCancellingParty(boolean buyerCancels) {
        String suffix = buyerCancels ? "buyer" : "seller";
        long sellerId = authService.register("cancel_s_" + suffix, "123456", "卖家", "东校区").user().id();
        long buyerId = authService.register("cancel_b_" + suffix, "123456", "买家", "东校区").user().id();
        User seller = users.findById(sellerId).orElseThrow();
        User buyer = users.findById(buyerId).orElseThrow();
        ItemView item = itemService.publish(seller, "旧台灯", "", 1000, "生活", "GOOD");
        OrderView order = orderService.create(buyer, item.id());
        User actor = buyerCancels ? buyer : seller;
        long otherId = buyerCancels ? sellerId : buyerId;

        assertEquals("CANCELLED", orderService.cancel(actor, order.id(), "时间不合适").status());
        assertEquals("ON_SALE", itemService.detail(item.id()).status());
        assertEquals(CreditPolicy.BASE_SCORE - 1, users.findById(actor.getId()).orElseThrow().getCreditScore());
        assertEquals(CreditPolicy.BASE_SCORE, users.findById(otherId).orElseThrow().getCreditScore());
    }
}
