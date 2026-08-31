package com.example.fitness.exercise.vo;
import lombok.Data;
@Data
public class ExercisePresetVO {
    private Long id;
    private String bodyPartCode;
    private String bodyPartName;
    private String actionName;
    private Integer sort;
    private Boolean isBuiltin;
}
