package com.example.fitness.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class NutritionCalcVO {
    private BigDecimal bmr;
    private BigDecimal targetCalories;
    private BigDecimal protein;
    private BigDecimal carbs;
    private BigDecimal fat;
    private String dayType;
    private String goal;
}
