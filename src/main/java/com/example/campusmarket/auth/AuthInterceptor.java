package com.example.campusmarket.auth;

import com.example.campusmarket.common.BusinessException;
import com.example.campusmarket.common.ErrorCode;
import com.example.campusmarket.user.User;
import com.example.campusmarket.user.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 鉴权拦截器：/api/auth/** 与商品公开查询放行，其余 /api/** 必须携带有效 Bearer 令牌。
 * 采用拦截器而非 Spring Security，是为了让鉴权流程完全由本项目代码实现，
 * 便于在报告中逐行说明（见 docs/03-design.md 的技术选型对比）。
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private static final String HEADER = "Authorization";
    private static final String PREFIX = "Bearer ";
    private static final String CURRENT_USER = "currentUser";

    private final TokenService tokenService;
    private final UserRepository userRepository;

    public AuthInterceptor(TokenService tokenService, UserRepository userRepository) {
        this.tokenService = tokenService;
        this.userRepository = userRepository;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String path = request.getRequestURI();
        if (isPublic(path, request.getMethod())) {
            return true;
        }
        String header = request.getHeader(HEADER);
        if (header == null || !header.startsWith(PREFIX)) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        long userId = tokenService.verify(header.substring(PREFIX.length()).trim());
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED, "用户不存在"));
        request.setAttribute(CURRENT_USER, user);
        return true;
    }

    private boolean isPublic(String path, String method) {
        if (path.startsWith("/api/auth/")) {
            return true;
        }
        if (!"GET".equalsIgnoreCase(method)) {
            return false;
        }
        return path.equals("/api/items") || path.matches("/api/items/\\d+");
    }
}
