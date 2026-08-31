package com.example.fitness.workout;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

/**
 * 训练记录与统计服务；按 userId 隔离数据，并通过 Feign 校验动作是否存在于 exercise-service。
 */
@SpringBootApplication
@EnableFeignClients
@ComponentScan(basePackages = "com.example.fitness")
@MapperScan("com.example.fitness.workout.mapper")
public class WorkoutApplication {
    public static void main(String[] args) {
        SpringApplication.run(WorkoutApplication.class, args);
    }
}
