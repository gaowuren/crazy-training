package com.example.fitness.service;

import com.example.fitness.dto.WorkoutCreateRequest;
import com.example.fitness.vo.WorkoutDetailVO;
import com.example.fitness.vo.WorkoutHistoryVO;

import java.util.List;

public interface WorkoutService {
    Long createWorkout(WorkoutCreateRequest request);

    WorkoutDetailVO getDetail(Long id);

    void deleteWorkout(Long id);

    List<WorkoutHistoryVO> getHistory();
}
