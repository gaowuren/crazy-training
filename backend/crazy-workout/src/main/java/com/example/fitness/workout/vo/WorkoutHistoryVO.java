package com.example.fitness.workout.vo;
import lombok.Data;
import java.time.LocalDate;
@Data
public class WorkoutHistoryVO {
    private Long id;
    private String name;
    private LocalDate date;
    private Integer itemCount;
}
