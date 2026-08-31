package com.example.fitness.exercise.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.fitness.common.BusinessException;
import com.example.fitness.exercise.dto.ExercisePresetCreateRequest;
import com.example.fitness.exercise.dto.ExercisePresetUpdateRequest;
import com.example.fitness.exercise.entity.ExercisePreset;
import com.example.fitness.exercise.mapper.ExercisePresetMapper;
import com.example.fitness.exercise.service.BodyPartService;
import com.example.fitness.exercise.service.ExercisePresetService;
import com.example.fitness.exercise.vo.ExercisePresetVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ExercisePresetServiceImpl implements ExercisePresetService {
    private final ExercisePresetMapper exercisePresetMapper;
    private final BodyPartService bodyPartService;

    @Override
    public List<ExercisePresetVO> listByBodyPart(String bodyPartCode) {
        List<ExercisePreset> presets = exercisePresetMapper.selectList(
                new LambdaQueryWrapper<ExercisePreset>()
                        .eq(bodyPartCode != null && !bodyPartCode.isBlank(), ExercisePreset::getBodyPartCode, bodyPartCode)
                        .orderByAsc(ExercisePreset::getBodyPartCode)
                        .orderByAsc(ExercisePreset::getSort)
                        .orderByAsc(ExercisePreset::getId)
        );
        Map<String, String> partNames = bodyPartService.nameMap();
        return presets.stream().map(p -> toVO(p, partNames)).toList();
    }

    @Override
    public Long create(ExercisePresetCreateRequest request) {
        if (!bodyPartService.exists(request.getBodyPartCode())) {
            throw new BusinessException("训练部位不存在");
        }
        if (existsAction(request.getBodyPartCode(), request.getActionName(), null)) {
            throw new BusinessException("该部位下动作已存在");
        }
        ExercisePreset preset = new ExercisePreset();
        preset.setBodyPartCode(request.getBodyPartCode());
        preset.setActionName(request.getActionName());
        preset.setSort(request.getSort() != null ? request.getSort() : 99);
        preset.setIsBuiltin(0);
        exercisePresetMapper.insert(preset);
        return preset.getId();
    }

    @Override
    public void update(Long id, ExercisePresetUpdateRequest request) {
        ExercisePreset preset = getPresetOrThrow(id);
        if (existsAction(preset.getBodyPartCode(), request.getActionName(), id)) {
            throw new BusinessException("该部位下动作已存在");
        }
        preset.setActionName(request.getActionName());
        if (request.getSort() != null) {
            preset.setSort(request.getSort());
        }
        exercisePresetMapper.updateById(preset);
    }

    @Override
    public void delete(Long id) {
        ExercisePreset preset = getPresetOrThrow(id);
        if (preset.getIsBuiltin() != null && preset.getIsBuiltin() == 1) {
            throw new BusinessException("内置动作不可删除");
        }
        // 微服务拆分后未跨服务校验 workout 引用；若需强一致可经 Feign 查 workout-service
        exercisePresetMapper.deleteById(id);
    }

    @Override
    public boolean isValidAction(String bodyPartCode, String actionName) {
        return exercisePresetMapper.selectCount(
                new LambdaQueryWrapper<ExercisePreset>()
                        .eq(ExercisePreset::getBodyPartCode, bodyPartCode)
                        .eq(ExercisePreset::getActionName, actionName)
        ) > 0;
    }

    private ExercisePreset getPresetOrThrow(Long id) {
        ExercisePreset preset = exercisePresetMapper.selectById(id);
        if (preset == null) {
            throw new BusinessException("动作不存在");
        }
        return preset;
    }

    private boolean existsAction(String bodyPartCode, String actionName, Long excludeId) {
        LambdaQueryWrapper<ExercisePreset> wrapper = new LambdaQueryWrapper<ExercisePreset>()
                .eq(ExercisePreset::getBodyPartCode, bodyPartCode)
                .eq(ExercisePreset::getActionName, actionName);
        if (excludeId != null) {
            wrapper.ne(ExercisePreset::getId, excludeId);
        }
        return exercisePresetMapper.selectCount(wrapper) > 0;
    }

    private ExercisePresetVO toVO(ExercisePreset preset, Map<String, String> partNames) {
        ExercisePresetVO vo = new ExercisePresetVO();
        vo.setId(preset.getId());
        vo.setBodyPartCode(preset.getBodyPartCode());
        vo.setBodyPartName(partNames.getOrDefault(preset.getBodyPartCode(), preset.getBodyPartCode()));
        vo.setActionName(preset.getActionName());
        vo.setSort(preset.getSort());
        vo.setIsBuiltin(preset.getIsBuiltin() != null && preset.getIsBuiltin() == 1);
        return vo;
    }
}
