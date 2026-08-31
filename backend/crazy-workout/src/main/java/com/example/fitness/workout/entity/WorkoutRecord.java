package com.example.fitness.workout.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 训练记录主表；按 userId 做多用户隔离，查询/删除必须校验归属。
 */
@Data
@TableName("workout_record")
public class WorkoutRecord {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属用户 ID，来自网关注入的 X-User-Id */
    private Long userId;

    private String name;
    private LocalDate date;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
