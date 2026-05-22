package com.example.fitness.service.impl;

import com.example.fitness.common.BusinessException;
import com.example.fitness.dto.NutritionCalcQuery;
import com.example.fitness.service.NutritionService;
import com.example.fitness.vo.NutritionCalcVO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class NutritionServiceImpl implements NutritionService {
    private static final BigDecimal BMR_FACTOR = new BigDecimal("24");
    private static final BigDecimal PROTEIN_FACTOR = new BigDecimal("2.0");
    private static final BigDecimal FAT_FACTOR = new BigDecimal("0.8");

    @Override
    public NutritionCalcVO calc(NutritionCalcQuery query) {
        if (query.getWeight() == null || query.getWeight().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("体重必须大于0");
        }

        String goal = query.getGoal().toLowerCase();
        String dayType = query.getDayType().toLowerCase();

        BigDecimal bmr = query.getWeight().multiply(BMR_FACTOR);
        BigDecimal targetCalories;
        if ("gain".equals(goal)) {
            targetCalories = bmr.add(new BigDecimal("300"));
        } else if ("cut".equals(goal)) {
            targetCalories = bmr.subtract(new BigDecimal("500"));
        } else {
            throw new BusinessException("goal 仅支持 gain 或 cut");
        }

        BigDecimal protein = query.getWeight().multiply(PROTEIN_FACTOR);
        BigDecimal fat = query.getWeight().multiply(FAT_FACTOR);
        BigDecimal remainCalories = targetCalories
                .subtract(protein.multiply(new BigDecimal("4")))
                .subtract(fat.multiply(new BigDecimal("9")));
        BigDecimal carbs = remainCalories.divide(new BigDecimal("4"), 2, RoundingMode.HALF_UP);

        BigDecimal cycleFactor;
        if ("high".equals(dayType)) {
            cycleFactor = new BigDecimal("1.2");
        } else if ("low".equals(dayType)) {
            cycleFactor = new BigDecimal("0.8");
        } else if ("normal".equals(dayType)) {
            cycleFactor = BigDecimal.ONE;
        } else {
            throw new BusinessException("dayType 仅支持 high、low、normal");
        }

        carbs = carbs.multiply(cycleFactor);
        if (carbs.compareTo(BigDecimal.ZERO) < 0) {
            carbs = BigDecimal.ZERO;
        }

        NutritionCalcVO vo = new NutritionCalcVO();
        vo.setBmr(scale(bmr));
        vo.setTargetCalories(scale(targetCalories));
        vo.setProtein(scale(protein));
        vo.setFat(scale(fat));
        vo.setCarbs(scale(carbs));
        vo.setGoal(goal);
        vo.setDayType(dayType);
        return vo;
    }

    private BigDecimal scale(BigDecimal source) {
        return source.setScale(2, RoundingMode.HALF_UP);
    }
}
