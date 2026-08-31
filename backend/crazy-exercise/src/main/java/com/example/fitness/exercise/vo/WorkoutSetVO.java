package com.example.fitness.exercise.vo;
import lombok.Data;
import java.math.BigDecimal;
@Data
public class WorkoutSetVO {
    private Integer reps;
    private BigDecimal weight;
    private Integer restSeconds;
}
