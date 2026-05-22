package com.example.fitness.vo;

import lombok.Data;

import java.util.List;

@Data
public class WorkoutItemVO {
    private Long id;
    private String bodyPartCode;
    private String bodyPartName;
    private String actionName;
    private Integer sets;
    private List<WorkoutSetVO> setDetails;
}
