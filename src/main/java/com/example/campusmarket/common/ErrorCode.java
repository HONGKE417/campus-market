package com.example.campusmarket.common;

/**
 * 业务错误码。前三位与 HTTP 状态码对齐，后两位用于区分具体场景。
 */
public enum ErrorCode {

    INVALID_PARAM(40001, "请求参数不合法"),
    UNAUTHORIZED(40100, "未登录或登录已过期"),
    FORBIDDEN(40300, "无权执行该操作"),
    NOT_FOUND(40400, "资源不存在"),
    CONFLICT(40900, "当前状态不允许该操作"),
    INTERNAL(50000, "服务器内部错误");

    private final int code;
    private final String defaultMessage;

    ErrorCode(int code, String defaultMessage) {
        this.code = code;
        this.defaultMessage = defaultMessage;
    }

    public int code() {
        return code;
    }

    public String defaultMessage() {
        return defaultMessage;
    }
}
