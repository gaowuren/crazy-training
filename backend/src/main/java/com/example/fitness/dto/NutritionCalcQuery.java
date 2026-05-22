package com.example.fitness.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class NutritionCalcQuery {
    @DecimalMin(value = "1.0", message = "体重必须大于0")
    private BigDecimal weight;

    @NotBlank(message = "目标不能为空")
    private String goal;

    @NotBlank(message = "碳循环日类型不能为空")
    private String dayType;
}
