package com.example.fitness.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("exercise_preset")
public class ExercisePreset {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String bodyPartCode;
    private String actionName;
    private Integer sort;
    private Integer isBuiltin;
}
