package com.example.fitness.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class WorkoutCreateRequest {
    @NotNull(message = "日期不能为空")
    private LocalDate date;

    @NotBlank(message = "训练名称不能为空")
    private String name;

    @NotEmpty(message = "训练项目不能为空")
    @Valid
    private List<WorkoutItemRequest> items;
}
