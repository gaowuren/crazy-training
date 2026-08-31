package com.example.fitness.nutrition.service.impl;

import com.example.fitness.common.BusinessException;
import com.example.fitness.nutrition.dto.NutritionCalcQuery;
import com.example.fitness.nutrition.service.NutritionService;
import com.example.fitness.nutrition.vo.NutritionCalcVO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 热量与宏量营养素计算：BMR 采用 Mifflin-St Jeor 公式，TDEE = BMR × 活动系数。
 * 目标热量基于 TDEE：增肌 +300 kcal，减脂 -500 kcal。
 * 碳循环（高/低碳水日）仅用于减脂；增肌期碳水按盈余恒定分配，不做循环。
 */
@Service
public class NutritionServiceImpl implements NutritionService {

    private static final BigDecimal PROTEIN_FACTOR = new BigDecimal("2.0");
    private static final BigDecimal FAT_FACTOR = new BigDecimal("0.8");
    private static final String DEFAULT_ACTIVITY = "moderate";

    @Override
    public NutritionCalcVO calc(NutritionCalcQuery query) {
        if (query.getWeight() == null || query.getWeight().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("体重必须大于0");
        }

        String goal = query.getGoal().toLowerCase();
        String dayType = query.getDayType() == null || query.getDayType().isBlank()
                ? "normal"
                : query.getDayType().toLowerCase();
        String gender = query.getGender().toLowerCase();
        String activityLevel = query.getActivityLevel() == null || query.getActivityLevel().isBlank()
                ? DEFAULT_ACTIVITY
                : query.getActivityLevel().toLowerCase();

        BigDecimal bmr = calcBmr(query.getWeight(), query.getHeight(), query.getAge(), gender);
        BigDecimal activityFactor = resolveActivityFactor(activityLevel);
        BigDecimal tdee = bmr.multiply(activityFactor).setScale(2, RoundingMode.HALF_UP);

        BigDecimal targetCalories;
        if ("gain".equals(goal)) {
            targetCalories = tdee.add(new BigDecimal("300"));
        } else if ("cut".equals(goal)) {
            targetCalories = tdee.subtract(new BigDecimal("500"));
        } else {
            throw new BusinessException("goal 仅支持 gain 或 cut");
        }

        BigDecimal protein = query.getWeight().multiply(PROTEIN_FACTOR);
        BigDecimal fat = query.getWeight().multiply(FAT_FACTOR);
        BigDecimal remainCalories = targetCalories
                .subtract(protein.multiply(new BigDecimal("4")))
                .subtract(fat.multiply(new BigDecimal("9")));
        BigDecimal carbs = remainCalories.divide(new BigDecimal("4"), 2, RoundingMode.HALF_UP);

        // 增肌：稳定盈余，不做碳循环；减脂：按高/普通/低碳日调整碳水
        if ("cut".equals(goal)) {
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
        } else {
            dayType = "normal";
        }

        if (carbs.compareTo(BigDecimal.ZERO) < 0) {
            carbs = BigDecimal.ZERO;
        }

        NutritionCalcVO vo = new NutritionCalcVO();
        vo.setBmr(scale(bmr));
        vo.setTdee(scale(tdee));
        vo.setTargetCalories(scale(targetCalories));
        vo.setProtein(scale(protein));
        vo.setFat(scale(fat));
        vo.setCarbs(scale(carbs));
        vo.setGender(gender);
        vo.setAge(query.getAge());
        vo.setHeight(query.getHeight());
        vo.setActivityLevel(activityLevel);
        vo.setGoal(goal);
        vo.setDayType(dayType);
        return vo;
    }

    /**
     * Mifflin-St Jeor (1990)
     * 男：10W + 6.25H - 5A + 5；女：10W + 6.25H - 5A - 161
     */
    private BigDecimal calcBmr(BigDecimal weight, BigDecimal height, Integer age, String gender) {
        BigDecimal base = weight.multiply(new BigDecimal("10"))
                .add(height.multiply(new BigDecimal("6.25")))
                .subtract(new BigDecimal(age).multiply(new BigDecimal("5")));
        if ("male".equals(gender)) {
            return base.add(new BigDecimal("5"));
        }
        if ("female".equals(gender)) {
            return base.subtract(new BigDecimal("161"));
        }
        throw new BusinessException("gender 仅支持 male 或 female");
    }

    private BigDecimal resolveActivityFactor(String activityLevel) {
        return switch (activityLevel) {
            case "sedentary" -> new BigDecimal("1.2");
            case "light" -> new BigDecimal("1.375");
            case "moderate" -> new BigDecimal("1.55");
            case "active" -> new BigDecimal("1.725");
            case "very_active" -> new BigDecimal("1.9");
            default -> throw new BusinessException("activityLevel 仅支持 sedentary、light、moderate、active、very_active");
        };
    }

    private BigDecimal scale(BigDecimal source) {
        return source.setScale(2, RoundingMode.HALF_UP);
    }
}
