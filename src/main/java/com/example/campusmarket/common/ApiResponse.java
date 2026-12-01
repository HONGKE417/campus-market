package com.example.campusmarket.common;

/**
 * 统一响应包装。code=0 表示成功，非 0 为业务错误码。
 * 说明：使用 Java 21 record，序列化由 Spring 自带的 JSON 支持完成。
 */
public record ApiResponse<T>(int code, String message, T data) {

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(0, "ok", data);
    }

    public static ApiResponse<Void> fail(int code, String message) {
        return new ApiResponse<>(code, message, null);
    }
}
