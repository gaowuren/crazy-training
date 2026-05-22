package com.example.fitness.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class WorkoutItemRequest {
    @NotBlank(message = "训练部位不能为空")
    private String bodyPartCode;

    @NotBlank(message = "动作名称不能为空")
    private String actionName;

    @NotEmpty(message = "每组明细不能为空")
    @Valid
    private List<WorkoutSetRequest> setDetails;
}
