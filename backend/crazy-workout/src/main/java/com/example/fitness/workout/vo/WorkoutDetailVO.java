package com.example.fitness.workout.vo;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;
@Data
public class WorkoutDetailVO {
    private Long id;
    private String name;
    private LocalDate date;
    private List<WorkoutItemVO> items;
}
