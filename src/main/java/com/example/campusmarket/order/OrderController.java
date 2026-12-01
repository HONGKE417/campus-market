package com.example.campusmarket.order;

import com.example.campusmarket.auth.CurrentUser;
import com.example.campusmarket.common.ApiResponse;
import com.example.campusmarket.user.User;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ApiResponse<OrderView> create(@CurrentUser User user,
                                         @Valid @RequestBody CreateRequest request) {
        return ApiResponse.ok(orderService.create(user, request.itemId()));
    }

    @PostMapping("/{id}/confirm")
    public ApiResponse<OrderView> confirm(@CurrentUser User user, @PathVariable long id) {
        return ApiResponse.ok(orderService.confirm(user, id));
    }

    @PostMapping("/{id}/complete")
    public ApiResponse<OrderView> complete(@CurrentUser User user, @PathVariable long id) {
        return ApiResponse.ok(orderService.complete(user, id));
    }

    @PostMapping("/{id}/cancel")
    public ApiResponse<OrderView> cancel(@CurrentUser User user, @PathVariable long id,
                                         @RequestBody(required = false) CancelRequest request) {
        String reason = request == null ? null : request.reason();
        return ApiResponse.ok(orderService.cancel(user, id, reason));
    }

    @GetMapping("/mine")
    public ApiResponse<List<OrderView>> mine(@CurrentUser User user) {
        return ApiResponse.ok(orderService.mine(user));
    }

    public record CreateRequest(@NotNull @Positive Long itemId) {
    }

    public record CancelRequest(@Size(max = 200) String reason) {
    }
}
