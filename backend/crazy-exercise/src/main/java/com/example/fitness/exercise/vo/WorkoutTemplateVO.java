package com.example.fitness.exercise.vo;
import lombok.Data;
import java.util.List;
@Data
public class WorkoutTemplateVO {
    private String code;
    private String name;
    private List<WorkoutTemplateItemVO> items;
}
