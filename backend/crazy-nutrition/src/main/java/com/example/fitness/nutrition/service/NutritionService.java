package com.example.fitness.nutrition.service;
import com.example.fitness.nutrition.dto.NutritionCalcQuery;
import com.example.fitness.nutrition.vo.NutritionCalcVO;
public interface NutritionService {
    NutritionCalcVO calc(NutritionCalcQuery query);
}
