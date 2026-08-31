package com.example.fitness.exercise.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ExercisePresetUpdateRequest {
    @NotBlank(message = "动作名称不能为空")
    private String actionName;
    @Min(value = 0, message = "排序不能小于0")
    private Integer sort;
}
