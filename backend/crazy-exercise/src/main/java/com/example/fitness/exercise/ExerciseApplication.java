package com.example.fitness.exercise;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * 动作库服务：部位、动作预设、三分化模板（主数据）。
 */
@SpringBootApplication
@ComponentScan(basePackages = "com.example.fitness")
@MapperScan("com.example.fitness.exercise.mapper")
public class ExerciseApplication {
    public static void main(String[] args) {
        SpringApplication.run(ExerciseApplication.class, args);
    }
}
