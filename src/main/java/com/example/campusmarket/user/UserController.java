package com.example.campusmarket.user;

import com.example.campusmarket.auth.CurrentUser;
import com.example.campusmarket.common.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ApiResponse<UserView> me(@CurrentUser User user) {
        return ApiResponse.ok(UserView.from(user));
    }

    @PatchMapping("/me")
    public ApiResponse<UserView> updateProfile(@CurrentUser User user,
                                               @Valid @RequestBody ProfileRequest request) {
        return ApiResponse.ok(userService.updateProfile(user, request.nickname(),
                request.campus(), request.contact()));
    }

    public record ProfileRequest(
            @Size(max = 20) String nickname,
            @Size(max = 32) String campus,
            @Size(max = 64) String contact) {
    }
}
