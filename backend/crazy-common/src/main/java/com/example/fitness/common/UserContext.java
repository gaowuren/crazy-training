package com.example.fitness.common;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 从当前请求读取网关注入的登录用户。
 * <p>
 * 依赖 Servlet 请求上下文，仅用于 WebMVC 业务服务（auth / workout 等），不适用于 Gateway（WebFlux）。
 */
public final class UserContext {

    private UserContext() {
    }

    /** 必须已登录，否则抛出业务异常 */
    public static Long requireUserId() {
        Long userId = currentUserId();
        if (userId == null) {
            throw new BusinessException("未登录");
        }
        return userId;
    }

    /** 未带身份头时返回 null（例如公开接口） */
    public static Long currentUserId() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            return null;
        }
        HttpServletRequest request = attrs.getRequest();
        String value = request.getHeader(UserHeaders.USER_ID);
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
