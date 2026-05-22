package com.example.fitness.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("workout_record")
public class WorkoutRecord {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private LocalDate date;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
