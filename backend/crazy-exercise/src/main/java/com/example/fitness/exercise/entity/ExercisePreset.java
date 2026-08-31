package com.example.fitness.exercise.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 动作预设；全局共享主数据，不按用户隔离。
 */
@Data
@TableName("exercise_preset")
public class ExercisePreset {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String bodyPartCode;
    private String actionName;
    private Integer sort;

    /** 1=系统内置不可删，0=用户自定义 */
    private Integer isBuiltin;
}
