package com.example.fitness.workout.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 单次训练下的动作明细；一组训练记录对应多条 item。
 */
@Data
@TableName("workout_item")
public class WorkoutItem {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long recordId;
    private String bodyPartCode;
    private String actionName;

    /**
     * 每组明细 JSON 字符串，元素结构同 WorkoutSetVO：reps、weight(kg)、restSeconds。
     */
    private String setDetails;
}
