package com.example.fitness.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class WorkoutSetRequest {
    @NotNull(message = "每组次数不能为空")
    @Min(value = 1, message = "每组次数至少为1")
    private Integer reps;

    @NotNull(message = "每组重量不能为空")
    @DecimalMin(value = "0.0", message = "每组重量不能小于0")
    private BigDecimal weight;

    @NotNull(message = "每组休息时间不能为空")
    @Min(value = 0, message = "每组休息时间不能小于0")
    private Integer restSeconds;
}
