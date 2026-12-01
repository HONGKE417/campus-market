package com.example.campusmarket.auth;

import com.example.campusmarket.common.BusinessException;
import com.example.campusmarket.common.ErrorCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;

/**
 * 自研的轻量级令牌签发与校验（HMAC-SHA256 + Base64URL）。
 * 设计说明见 docs/03-design.md：不引入 JWT 第三方库，便于逐行说明实现；
 * 令牌格式为 base64url(uid|exp|nonce) + "." + base64url(hmac)。
 */
@Service
public class TokenService {

    private static final Logger log = LoggerFactory.getLogger(TokenService.class);
    private static final String ALGORITHM = "HmacSHA256";

    private final byte[] secret;
    private final long ttlSeconds;
    private final SecureRandom random = new SecureRandom();

    public TokenService(@Value("${app.auth.secret}") String secret,
                        @Value("${app.auth.ttl-seconds:604800}") long ttlSeconds) {
        if (secret == null || secret.length() < 32) {
            log.warn("app.auth.secret 长度不足 32，生产环境请通过环境变量 APP_AUTH_SECRET 覆盖");
        }
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        this.ttlSeconds = ttlSeconds;
    }

    public String issue(long userId) {
        long expiresAt = Instant.now().getEpochSecond() + ttlSeconds;
        byte[] nonce = new byte[12];
        random.nextBytes(nonce);
        String payload = userId + "|" + expiresAt + "|"
                + Base64.getUrlEncoder().withoutPadding().encodeToString(nonce);
        String encoded = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(payload.getBytes(StandardCharsets.UTF_8));
        return encoded + "." + sign(encoded);
    }

    /**
     * 校验令牌并返回用户 id；任何不合法情况统一抛 401，不向外泄露具体原因。
     */
    public long verify(String token) {
        if (token == null || token.isBlank()) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        int dot = token.indexOf('.');
        if (dot <= 0 || dot == token.length() - 1) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        String encoded = token.substring(0, dot);
        String signature = token.substring(dot + 1);
        if (!MessageDigest.isEqual(sign(encoded).getBytes(StandardCharsets.UTF_8),
                signature.getBytes(StandardCharsets.UTF_8))) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }

        String payload;
        try {
            payload = new String(Base64.getUrlDecoder().decode(encoded), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException ex) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        String[] parts = payload.split("\\|");
        if (parts.length != 3) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        long userId;
        long expiresAt;
        try {
            userId = Long.parseLong(parts[0]);
            expiresAt = Long.parseLong(parts[1]);
        } catch (NumberFormatException ex) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        if (Instant.now().getEpochSecond() > expiresAt) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "登录已过期，请重新登录");
        }
        return userId;
    }

    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(new SecretKeySpec(secret, ALGORITHM));
            byte[] raw = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(raw);
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("令牌签名失败", ex);
        }
    }
}
