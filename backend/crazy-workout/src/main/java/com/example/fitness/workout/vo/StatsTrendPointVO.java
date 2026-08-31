package com.example.fitness.workout.vo;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
@Data
public class StatsTrendPointVO {
    private LocalDate date;
    private Integer workoutCount;
    private Integer totalSets;
    private BigDecimal totalVolume;
}
