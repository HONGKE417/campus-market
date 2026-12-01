package com.example.campusmarket.review;

import com.example.campusmarket.auth.CurrentUser;
import com.example.campusmarket.common.ApiResponse;
import com.example.campusmarket.user.User;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping
    public ApiResponse<ReviewView> create(@CurrentUser User user,
                                          @Valid @RequestBody CreateRequest request) {
        return ApiResponse.ok(reviewService.create(user, request.orderId(), request.rating(),
                request.comment()));
    }

    @GetMapping("/user/{userId}")
    public ApiResponse<List<ReviewView>> ofUser(@PathVariable long userId) {
        return ApiResponse.ok(reviewService.ofUser(userId));
    }

    public record CreateRequest(
            @NotNull @Positive Long orderId,
            @Min(1) @Max(5) int rating,
            @Size(max = 300) String comment) {
    }
}
