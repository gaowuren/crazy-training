package com.example.fitness.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * API 网关：统一入口、CORS、JWT 鉴权后转发到 Nacos 上的各业务服务。
 * 不扫描 common 包（避免拉入 Servlet 版异常处理）；JWT 工具在过滤器中直接 new。
 */
@SpringBootApplication
@EnableDiscoveryClient
public class GatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}
