package com.example.fitness.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.fitness.common.BusinessException;
import com.example.fitness.dto.ExercisePresetCreateRequest;
import com.example.fitness.dto.ExercisePresetUpdateRequest;
import com.example.fitness.entity.BodyPart;
import com.example.fitness.entity.ExercisePreset;
import com.example.fitness.entity.WorkoutItem;
import com.example.fitness.mapper.BodyPartMapper;
import com.example.fitness.mapper.ExercisePresetMapper;
import com.example.fitness.mapper.WorkoutItemMapper;
import com.example.fitness.service.ExercisePresetService;
import com.example.fitness.vo.ExercisePresetVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ExercisePresetServiceImpl implements ExercisePresetService {
    private final ExercisePresetMapper exercisePresetMapper;
    private final BodyPartMapper bodyPartMapper;
    private final WorkoutItemMapper workoutItemMapper;

    @Override
    public List<ExercisePresetVO> listByBodyPart(String bodyPartCode) {
        List<ExercisePreset> presets = exercisePresetMapper.selectList(
                new LambdaQueryWrapper<ExercisePreset>()
                        .eq(bodyPartCode != null && !bodyPartCode.isBlank(), ExercisePreset::getBodyPartCode, bodyPartCode)
                        .orderByAsc(ExercisePreset::getBodyPartCode)
                        .orderByAsc(ExercisePreset::getSort)
                        .orderByAsc(ExercisePreset::getId)
        );
        Map<String, String> partNames = loadBodyPartNames();
        return presets.stream().map(p -> toVO(p, partNames)).toList();
    }

    @Override
    public Long create(ExercisePresetCreateRequest request) {
        BodyPart part = bodyPartMapper.selectOne(
                new LambdaQueryWrapper<BodyPart>().eq(BodyPart::getCode, request.getBodyPartCode()).last("LIMIT 1")
        );
        if (part == null) {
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
        long used = workoutItemMapper.selectCount(
                new LambdaQueryWrapper<WorkoutItem>()
                        .eq(WorkoutItem::getBodyPartCode, preset.getBodyPartCode())
                        .eq(WorkoutItem::getActionName, preset.getActionName())
        );
        if (used > 0) {
            throw new BusinessException("该动作已被训练记录引用，无法删除");
        }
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

    private Map<String, String> loadBodyPartNames() {
        Map<String, String> map = new HashMap<>();
        bodyPartMapper.selectList(new LambdaQueryWrapper<>()).forEach(p -> map.put(p.getCode(), p.getName()));
        return map;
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
