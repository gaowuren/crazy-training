package com.example.fitness.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("workout_item")
public class WorkoutItem {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long recordId;

    private String bodyPartCode;

    private String actionName;

    private String setDetails;
}
