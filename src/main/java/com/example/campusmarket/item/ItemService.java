package com.example.campusmarket.item;

import com.example.campusmarket.common.BusinessException;
import com.example.campusmarket.common.ErrorCode;
import com.example.campusmarket.user.User;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 商品业务：发布、检索、详情、修改、下架。
 * 所有写操作都会校验“当前用户是否为卖家”，并把非法状态迁移挡在业务层。
 */
@Service
public class ItemService {

    private static final int MAX_PAGE_SIZE = 50;
    private static final long MAX_PRICE_CENTS = 10_000_000L;

    private final ItemRepository items;

    public ItemService(ItemRepository items) {
        this.items = items;
    }

    @Transactional
    public ItemView publish(User seller, String title, String description, long priceCents,
                            String category, String conditionGrade) {
        validatePrice(priceCents);
        Item item = new Item(seller, title, description, priceCents, category, conditionGrade);
        return ItemView.from(items.save(item));
    }

    @Transactional(readOnly = true)
    public PageResult<ItemView> search(String keyword, String category, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        Specification<Item> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("status"), ItemStatus.ON_SALE));
            if (category != null && !category.isBlank()) {
                predicates.add(cb.equal(root.get("category"), category.trim()));
            }
            if (keyword != null && !keyword.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("title")),
                        "%" + keyword.trim().toLowerCase() + "%"));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Page<Item> result = items.findAll(spec,
                PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createdAt")));
        List<ItemView> views = result.getContent().stream().map(ItemView::from).toList();
        return new PageResult<>(views, result.getTotalElements(), result.getNumber(), result.getSize());
    }

    @Transactional
    public ItemView detail(long id) {
        Item item = items.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "商品不存在"));
        item.increaseViewCount();
        return ItemView.from(item);
    }

    @Transactional(readOnly = true)
    public List<ItemView> mine(User seller) {
        return items.findAll((root, query, cb) -> cb.equal(root.get("seller").get("id"), seller.getId()),
                        Sort.by(Sort.Direction.DESC, "createdAt"))
                .stream()
                .map(ItemView::from)
                .toList();
    }

    @Transactional
    public ItemView update(User actor, long id, String title, String description, Long priceCents,
                           String category, String conditionGrade) {
        Item item = requireOwned(actor, id);
        if (item.getStatus() == ItemStatus.SOLD) {
            throw new BusinessException(ErrorCode.CONFLICT, "已售出的商品不能再修改");
        }
        if (title != null) {
            item.setTitle(title);
        }
        if (description != null) {
            item.setDescription(description);
        }
        if (priceCents != null) {
            validatePrice(priceCents);
            item.setPriceCents(priceCents);
        }
        if (category != null) {
            item.setCategory(category);
        }
        if (conditionGrade != null) {
            item.setConditionGrade(conditionGrade);
        }
        item.touch();
        return ItemView.from(item);
    }

    @Transactional
    public ItemView offShelf(User actor, long id) {
        Item item = requireOwned(actor, id);
        if (item.getStatus() == ItemStatus.SOLD) {
            throw new BusinessException(ErrorCode.CONFLICT, "已售出的商品无需下架");
        }
        item.setStatus(ItemStatus.OFF_SHELF);
        item.touch();
        return ItemView.from(item);
    }

    private Item requireOwned(User actor, long id) {
        Item item = items.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "商品不存在"));
        if (!item.getSeller().getId().equals(actor.getId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "只能操作自己发布的商品");
        }
        return item;
    }

    private void validatePrice(long priceCents) {
        if (priceCents <= 0 || priceCents > MAX_PRICE_CENTS) {
            throw new BusinessException(ErrorCode.INVALID_PARAM, "价格必须在 0.01 元到 10 万元之间");
        }
    }

    public record PageResult<T>(List<T> list, long total, int page, int size) {
    }
}
