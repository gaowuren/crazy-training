package com.example.fitness.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.fitness.entity.ExercisePreset;
import com.example.fitness.mapper.ExercisePresetMapper;
import com.example.fitness.service.ExercisePresetService;
import com.example.fitness.vo.ExercisePresetVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExercisePresetServiceImpl implements ExercisePresetService {
    private final ExercisePresetMapper exercisePresetMapper;

    @Override
    public List<ExercisePresetVO> listByBodyPart(String bodyPartCode) {
        List<ExercisePreset> presets = exercisePresetMapper.selectList(
                new LambdaQueryWrapper<ExercisePreset>()
                        .eq(bodyPartCode != null && !bodyPartCode.isBlank(), ExercisePreset::getBodyPartCode, bodyPartCode)
                        .orderByAsc(ExercisePreset::getBodyPartCode)
                        .orderByAsc(ExercisePreset::getSort)
                        .orderByAsc(ExercisePreset::getId)
        );
        return presets.stream().map(preset -> {
            ExercisePresetVO vo = new ExercisePresetVO();
            vo.setBodyPartCode(preset.getBodyPartCode());
            vo.setActionName(preset.getActionName());
            return vo;
        }).toList();
    }

    @Override
    public boolean isValidAction(String bodyPartCode, String actionName) {
        return exercisePresetMapper.selectCount(
                new LambdaQueryWrapper<ExercisePreset>()
                        .eq(ExercisePreset::getBodyPartCode, bodyPartCode)
                        .eq(ExercisePreset::getActionName, actionName)
        ) > 0;
    }
}
