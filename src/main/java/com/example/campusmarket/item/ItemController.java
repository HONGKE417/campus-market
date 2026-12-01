package com.example.campusmarket.item;

import com.example.campusmarket.auth.CurrentUser;
import com.example.campusmarket.common.ApiResponse;
import com.example.campusmarket.user.User;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @GetMapping
    public ApiResponse<ItemService.PageResult<ItemView>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ApiResponse.ok(itemService.search(keyword, category, page, size));
    }

    @GetMapping("/mine")
    public ApiResponse<List<ItemView>> mine(@CurrentUser User user) {
        return ApiResponse.ok(itemService.mine(user));
    }

    @GetMapping("/{id}")
    public ApiResponse<ItemView> detail(@PathVariable long id) {
        return ApiResponse.ok(itemService.detail(id));
    }

    @PostMapping
    public ApiResponse<ItemView> publish(@CurrentUser User user,
                                         @Valid @RequestBody PublishRequest request) {
        return ApiResponse.ok(itemService.publish(user, request.title(), request.description(),
                request.priceCents(), request.category(), request.conditionGrade()));
    }

    @PatchMapping("/{id}")
    public ApiResponse<ItemView> update(@CurrentUser User user,
                                        @PathVariable long id,
                                        @Valid @RequestBody UpdateRequest request) {
        return ApiResponse.ok(itemService.update(user, id, request.title(), request.description(),
                request.priceCents(), request.category(), request.conditionGrade()));
    }

    @PostMapping("/{id}/off-shelf")
    public ApiResponse<ItemView> offShelf(@CurrentUser User user, @PathVariable long id) {
        return ApiResponse.ok(itemService.offShelf(user, id));
    }

    public record PublishRequest(
            @NotBlank @Size(max = 60) String title,
            @Size(max = 2000) String description,
            @NotNull @Positive Long priceCents,
            @NotBlank @Size(max = 32) String category,
            @NotBlank @Size(max = 16) String conditionGrade) {
    }

    public record UpdateRequest(
            @Size(max = 60) String title,
            @Size(max = 2000) String description,
            @Positive Long priceCents,
            @Size(max = 32) String category,
            @Size(max = 16) String conditionGrade) {
    }
}
