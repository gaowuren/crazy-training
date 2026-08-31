package com.example.fitness.nutrition.vo;

import lombok.Data;

import java.math.BigDecimal;

/** 热量与宏量营养素计算结果。 */
@Data
public class NutritionCalcVO {
    /** 基础代谢（Mifflin-St Jeor），单位 kcal/天 */
    private BigDecimal bmr;

    /** 维持热量 = BMR × 活动系数，单位 kcal/天 */
    private BigDecimal tdee;

    /** 增肌/减脂目标热量，单位 kcal/天 */
    private BigDecimal targetCalories;

    private BigDecimal protein;
    private BigDecimal carbs;
    private BigDecimal fat;
    private String gender;
    private Integer age;
    private BigDecimal height;
    private String activityLevel;
    private String dayType;
    private String goal;
}
