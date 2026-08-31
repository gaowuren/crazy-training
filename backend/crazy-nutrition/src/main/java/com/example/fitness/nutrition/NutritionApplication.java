package com.example.fitness.nutrition;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * 营养热量计算服务（无状态、无库表）。
 */
@SpringBootApplication
@ComponentScan(basePackages = "com.example.fitness")
public class NutritionApplication {
    public static void main(String[] args) {
        SpringApplication.run(NutritionApplication.class, args);
    }
}
