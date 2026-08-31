package com.example.fitness.nutrition.controller;

import com.example.fitness.common.ApiResponse;
import com.example.fitness.nutrition.dto.NutritionCalcQuery;
import com.example.fitness.nutrition.service.NutritionService;
import com.example.fitness.nutrition.vo.NutritionCalcVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/nutrition")
@RequiredArgsConstructor
public class NutritionController {
    private final NutritionService nutritionService;

    @GetMapping("/calc")
    public ApiResponse<NutritionCalcVO> calc(@Valid @ModelAttribute NutritionCalcQuery query) {
        return ApiResponse.success(nutritionService.calc(query));
    }
}
