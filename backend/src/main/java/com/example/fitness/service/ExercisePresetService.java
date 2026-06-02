package com.example.fitness.service;

import com.example.fitness.dto.ExercisePresetCreateRequest;
import com.example.fitness.dto.ExercisePresetUpdateRequest;
import com.example.fitness.vo.ExercisePresetVO;

import java.util.List;

public interface ExercisePresetService {
    List<ExercisePresetVO> listByBodyPart(String bodyPartCode);

    Long create(ExercisePresetCreateRequest request);

    void update(Long id, ExercisePresetUpdateRequest request);

    void delete(Long id);

    boolean isValidAction(String bodyPartCode, String actionName);
}
