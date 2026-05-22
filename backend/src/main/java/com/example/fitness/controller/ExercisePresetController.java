package com.example.fitness.controller;

import com.example.fitness.common.ApiResponse;
import com.example.fitness.service.ExercisePresetService;
import com.example.fitness.vo.ExercisePresetVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/exercise-presets")
@RequiredArgsConstructor
public class ExercisePresetController {
    private final ExercisePresetService exercisePresetService;

    @GetMapping
    public ApiResponse<List<ExercisePresetVO>> list(@RequestParam(required = false) String bodyPartCode) {
        return ApiResponse.success(exercisePresetService.listByBodyPart(bodyPartCode));
    }
}
