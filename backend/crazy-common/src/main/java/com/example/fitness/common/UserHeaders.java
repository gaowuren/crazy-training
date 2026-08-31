package com.example.fitness.common;

/**
 * 网关与下游服务约定的身份透传头。
 * <p>
 * 仅应由 {@code gateway} 在校验 JWT 后写入；业务服务通过 {@link UserContext} 读取。
 * 客户端直接调用业务端口并伪造这些头属于不安全用法（学习环境可接受，生产需内网隔离）。
 */
public final class UserHeaders {
    public static final String USER_ID = "X-User-Id";
    public static final String USERNAME = "X-Username";

    private UserHeaders() {
    }
}
