package com.example.campusmarket.seed;

import com.example.campusmarket.auth.PasswordHasher;
import com.example.campusmarket.item.Item;
import com.example.campusmarket.item.ItemRepository;
import com.example.campusmarket.user.User;
import com.example.campusmarket.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 演示数据：仅在用户表为空且 app.seed.enabled=true 时写入，
 * 避免已有用户或业务数据的数据库重复初始化。
 */
@Component
public class DemoDataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    private final UserRepository users;
    private final ItemRepository items;
    private final PasswordHasher passwordHasher;
    private final boolean enabled;

    public DemoDataSeeder(UserRepository users, ItemRepository items, PasswordHasher passwordHasher,
                          @Value("${app.seed.enabled:true}") boolean enabled) {
        this.users = users;
        this.items = items;
        this.passwordHasher = passwordHasher;
        this.enabled = enabled;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!enabled || users.count() > 0) {
            return;
        }
        String hash = passwordHasher.hash("123456");
        User li = users.save(new User("stu_li", hash, "李同学", User.DEFAULT_CAMPUS));
        User wang = users.save(new User("stu_wang", hash, "王同学", User.DEFAULT_CAMPUS));
        User zhao = users.save(new User("stu_zhao", hash, "赵同学", User.DEFAULT_CAMPUS));

        List<Item> demoItems = List.of(
                new Item(li, "二手自行车（27 寸）", "骑了一年，刹车和变速正常，送车锁。", 32000, "交通", "GOOD"),
                new Item(li, "Java 程序设计教材（第 6 版）", "有少量笔记，不影响阅读。", 3500, "书籍", "LIKE_NEW"),
                new Item(wang, "机械键盘 87 键", "红轴，键帽齐全，宿舍自提。", 18000, "数码", "LIKE_NEW"),
                new Item(wang, "显示器 24 寸", "毕业出，无坏点，支持 HDMI。", 45000, "数码", "GOOD"),
                new Item(zhao, "羽毛球拍两只", "送三个球，拍线刚换。", 9000, "运动", "FAIR"),
                new Item(zhao, "宿舍小冰箱", "制冷正常，仅限自提。", 26000, "生活", "FAIR")
        );
        items.saveAll(demoItems);
        log.info("演示数据已写入：3 个用户（stu_li / stu_wang / stu_zhao，口令 123456），6 件商品");
    }
}
