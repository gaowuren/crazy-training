package com.example.fitness.auth;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * 用户认证服务：注册/登录、发 JWT、Redis 会话缓存。
 * {@code @ComponentScan} 扫到 common，以便启用统一异常处理。
 */
@SpringBootApplication
@ComponentScan(basePackages = "com.example.fitness")
@MapperScan("com.example.fitness.auth.mapper")
public class AuthApplication {
    public static void main(String[] args) {
        SpringApplication.run(AuthApplication.class, args);
    }
}
