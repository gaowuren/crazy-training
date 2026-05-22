package com.example.fitness.service;

import com.example.fitness.vo.ExercisePresetVO;

import java.util.List;

public interface ExercisePresetService {
    List<ExercisePresetVO> listByBodyPart(String bodyPartCode);

    boolean isValidAction(String bodyPartCode, String actionName);
}
