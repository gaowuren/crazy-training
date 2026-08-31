package com.example.fitness.nutrition.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

/** 热量计算入参；BMR 采用 Mifflin-St Jeor，TDEE = BMR × 活动系数。 */
@Data
public class NutritionCalcQuery {
    /** 体重，单位 kg */
    @NotNull(message = "体重不能为空")
    @DecimalMin(value = "1.0", message = "体重必须大于0")
    private BigDecimal weight;

    /** 身高，单位 cm */
    @NotNull(message = "身高不能为空")
    @DecimalMin(value = "100.0", message = "身高需在 100–250 cm 之间")
    @DecimalMax(value = "250.0", message = "身高需在 100–250 cm 之间")
    private BigDecimal height;

    @NotNull(message = "年龄不能为空")
    @Min(value = 10, message = "年龄需在 10–100 岁之间")
    @Max(value = 100, message = "年龄需在 10–100 岁之间")
    private Integer age;

    /** male | female */
    @NotBlank(message = "性别不能为空")
    private String gender;

    /** sedentary / light / moderate / active / very_active，省略时默认 moderate */
    private String activityLevel;

    /** gain=增肌，cut=减脂 */
    @NotBlank(message = "目标不能为空")
    private String goal;

    /** 碳循环日类型 high/normal/low，仅 cut 时生效；增肌可省略 */
    private String dayType;
}
