package com.example.fitness.service;

import com.example.fitness.dto.NutritionCalcQuery;
import com.example.fitness.vo.NutritionCalcVO;

public interface NutritionService {
    NutritionCalcVO calc(NutritionCalcQuery query);
}
