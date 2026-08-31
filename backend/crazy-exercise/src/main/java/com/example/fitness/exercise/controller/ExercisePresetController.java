package com.example.fitness.exercise.controller;

import com.example.fitness.common.ApiResponse;
import com.example.fitness.exercise.dto.ExercisePresetCreateRequest;
import com.example.fitness.exercise.dto.ExercisePresetUpdateRequest;
import com.example.fitness.exercise.service.ExercisePresetService;
import com.example.fitness.exercise.vo.ExercisePresetVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/exercise-presets")
@RequiredArgsConstructor
public class ExercisePresetController {
    private final ExercisePresetService exercisePresetService;

    @GetMapping
    public ApiResponse<List<ExercisePresetVO>> list(@RequestParam(required = false) String bodyPartCode) {
        return ApiResponse.success(exercisePresetService.listByBodyPart(bodyPartCode));
    }

    @PostMapping
    public ApiResponse<Map<String, Long>> create(@Valid @RequestBody ExercisePresetCreateRequest request) {
        return ApiResponse.success(Map.of("id", exercisePresetService.create(request)));
    }

    @PutMapping("/{id}")
    public ApiResponse<Void> update(@PathVariable Long id, @Valid @RequestBody ExercisePresetUpdateRequest request) {
        exercisePresetService.update(id, request);
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        exercisePresetService.delete(id);
        return ApiResponse.success();
    }
}
