package com.example.fitness.exercise.vo;
import lombok.Data;
import java.util.List;
@Data
public class WorkoutTemplateItemVO {
    private String bodyPartCode;
    private String bodyPartName;
    private String actionName;
    private List<WorkoutSetVO> setDetails;
}
