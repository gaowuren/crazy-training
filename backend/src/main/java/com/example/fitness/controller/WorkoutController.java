package com.example.fitness.controller;

import com.example.fitness.common.ApiResponse;
import com.example.fitness.dto.WorkoutCreateRequest;
import com.example.fitness.service.WorkoutService;
import com.example.fitness.vo.WorkoutDetailVO;
import com.example.fitness.vo.WorkoutHistoryVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/workout")
@RequiredArgsConstructor
@Validated
public class WorkoutController {
    private final WorkoutService workoutService;

    @PostMapping
    public ApiResponse<Map<String, Long>> createWorkout(@Valid @RequestBody WorkoutCreateRequest request) {
        Long id = workoutService.createWorkout(request);
        return ApiResponse.success(Map.of("id", id));
    }

    @GetMapping("/{id}")
    public ApiResponse<WorkoutDetailVO> detail(@PathVariable Long id) {
        return ApiResponse.success(workoutService.getDetail(id));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        workoutService.deleteWorkout(id);
        return ApiResponse.success();
    }

    @GetMapping("/history")
    public ApiResponse<List<WorkoutHistoryVO>> history() {
        return ApiResponse.success(workoutService.getHistory());
    }
}
