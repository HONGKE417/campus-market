package com.example.campusmarket.user;

import com.example.campusmarket.auth.PasswordHasher;
import com.example.campusmarket.auth.TokenService;
import com.example.campusmarket.common.BusinessException;
import com.example.campusmarket.common.ErrorCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 注册与登录。登录失败统一返回同一条提示，避免通过错误信息枚举用户名。
 */
@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordHasher passwordHasher;
    private final TokenService tokenService;

    public AuthService(UserRepository users, PasswordHasher passwordHasher, TokenService tokenService) {
        this.users = users;
        this.passwordHasher = passwordHasher;
        this.tokenService = tokenService;
    }

    @Transactional
    public LoginResult register(String username, String rawPassword, String nickname, String campus) {
        if (users.existsByUsername(username)) {
            throw new BusinessException(ErrorCode.CONFLICT, "用户名已被占用");
        }
        String registeredCampus = campus == null || campus.isBlank() ? User.DEFAULT_CAMPUS : campus;
        User user = new User(username, passwordHasher.hash(rawPassword), nickname, registeredCampus);
        users.save(user);
        return issue(user);
    }

    @Transactional(readOnly = true)
    public LoginResult login(String username, String rawPassword) {
        User user = users.findByUsername(username)
                .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED, "用户名或密码错误"));
        if (!passwordHasher.matches(rawPassword, user.getPasswordHash())) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "用户名或密码错误");
        }
        return issue(user);
    }

    private LoginResult issue(User user) {
        return new LoginResult(tokenService.issue(user.getId()), UserView.from(user));
    }

    public record LoginResult(String token, UserView user) {
    }
}
