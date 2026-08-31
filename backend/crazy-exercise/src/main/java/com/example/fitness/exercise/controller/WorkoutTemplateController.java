package com.example.fitness.exercise.controller;

import com.example.fitness.common.ApiResponse;
import com.example.fitness.exercise.service.WorkoutTemplateService;
import com.example.fitness.exercise.vo.WorkoutTemplateVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/workout-templates")
@RequiredArgsConstructor
public class WorkoutTemplateController {
    private final WorkoutTemplateService workoutTemplateService;

    @GetMapping
    public ApiResponse<List<WorkoutTemplateVO>> list() {
        return ApiResponse.success(workoutTemplateService.listSummaries());
    }

    @GetMapping("/{code}")
    public ApiResponse<WorkoutTemplateVO> detail(@PathVariable String code) {
        return ApiResponse.success(workoutTemplateService.getByCode(code));
    }
}
