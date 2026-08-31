package com.example.fitness.workout.service;
import com.example.fitness.workout.dto.WorkoutCreateRequest;
import com.example.fitness.workout.vo.WorkoutDetailVO;
import com.example.fitness.workout.vo.WorkoutHistoryVO;
import java.util.List;
public interface WorkoutService {
    Long createWorkout(WorkoutCreateRequest request, Long userId);
    WorkoutDetailVO getDetail(Long id, Long userId);
    void deleteWorkout(Long id, Long userId);
    List<WorkoutHistoryVO> getHistory(Long userId);
}
