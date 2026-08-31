package com.example.fitness.gateway;

import com.example.fitness.common.JwtUtils;
import com.example.fitness.common.UserHeaders;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 网关全局鉴权过滤器（信任边界）。
 * <p>
 * 流程：校验 JWT → 清除客户端可能伪造的身份头 → 写入网关可信的 {@code X-User-Id}/{@code X-Username}，
 * 下游业务服务通过 {@link com.example.fitness.common.UserContext} 读取，不再自行解析 Token。
 * <p>
 * 白名单与公开 GET 不要求登录，但仍会剥离伪造身份头，避免脏头透传。
 */
@Component
public class JwtAuthFilter implements GlobalFilter, Ordered {

    /** 完全放行（注册/登录） */
    private static final List<String> WHITE_LIST = List.of(
            "/api/auth/login",
            "/api/auth/register"
    );

    /** 仅 GET 公开：动作库只读、营养计算等 */
    private static final List<String> PUBLIC_GET_PREFIXES = List.of(
            "/api/body-parts",
            "/api/exercise-presets",
            "/api/workout-templates",
            "/api/nutrition"
    );

    private final JwtUtils jwtUtils;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    public JwtAuthFilter(@Value("${jwt.secret}") String secret,
                         @Value("${jwt.expire-ms:86400000}") long expireMs) {
        this.jwtUtils = new JwtUtils(secret, expireMs);
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        HttpMethod method = request.getMethod();

        // 预检 / 白名单 / 公开读：不验 JWT，但必须去掉伪造身份头
        if (HttpMethod.OPTIONS.equals(method) || isWhiteListed(path)
                || (HttpMethod.GET.equals(method) && isPublicGet(path))) {
            return chain.filter(exchange.mutate().request(stripUserHeaders(request)).build());
        }

        String auth = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (auth == null || !auth.startsWith("Bearer ")) {
            return unauthorized(exchange, "未登录或 Token 缺失");
        }
        try {
            Claims claims = jwtUtils.parse(auth.substring(7));
            Long userId = jwtUtils.getUserId(claims);
            String username = jwtUtils.getUsername(claims);
            // 必须先 remove 再 set：mutate().header() 是追加，否则客户端伪造的 X-User-Id 会排在前面被下游误读
            ServerHttpRequest mutated = request.mutate()
                    .headers(headers -> {
                        headers.remove(UserHeaders.USER_ID);
                        headers.remove(UserHeaders.USERNAME);
                        headers.set(UserHeaders.USER_ID, String.valueOf(userId));
                        headers.set(UserHeaders.USERNAME, username == null ? "" : username);
                    })
                    .build();
            return chain.filter(exchange.mutate().request(mutated).build());
        } catch (Exception e) {
            return unauthorized(exchange, "Token 无效或已过期");
        }
    }

    private ServerHttpRequest stripUserHeaders(ServerHttpRequest request) {
        return request.mutate()
                .headers(headers -> {
                    headers.remove(UserHeaders.USER_ID);
                    headers.remove(UserHeaders.USERNAME);
                })
                .build();
    }

    private boolean isWhiteListed(String path) {
        return WHITE_LIST.stream().anyMatch(p -> pathMatcher.match(p, path));
    }

    private boolean isPublicGet(String path) {
        return PUBLIC_GET_PREFIXES.stream().anyMatch(path::startsWith);
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        byte[] body = ("{\"code\":401,\"message\":\"" + message + "\",\"data\":null}")
                .getBytes(StandardCharsets.UTF_8);
        return exchange.getResponse().writeWith(Mono.just(exchange.getResponse().bufferFactory().wrap(body)));
    }

    /** 尽早执行，保证后续路由拿到已注入身份头的请求 */
    @Override
    public int getOrder() {
        return -100;
    }
}
