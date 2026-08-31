package com.example.fitness.workout.dto;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
@Data
public class WorkoutSetRequest {
    @NotNull @Min(1) private Integer reps;
    @NotNull @DecimalMin("0.0") private BigDecimal weight;
    @NotNull @Min(0) private Integer restSeconds;
}
