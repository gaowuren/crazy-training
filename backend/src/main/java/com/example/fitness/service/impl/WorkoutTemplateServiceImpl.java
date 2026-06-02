package com.example.fitness.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.fitness.common.BusinessException;
import com.example.fitness.entity.BodyPart;
import com.example.fitness.entity.WorkoutTemplate;
import com.example.fitness.entity.WorkoutTemplateItem;
import com.example.fitness.mapper.BodyPartMapper;
import com.example.fitness.mapper.WorkoutTemplateItemMapper;
import com.example.fitness.mapper.WorkoutTemplateMapper;
import com.example.fitness.service.WorkoutTemplateService;
import com.example.fitness.vo.WorkoutSetVO;
import com.example.fitness.vo.WorkoutTemplateItemVO;
import com.example.fitness.vo.WorkoutTemplateVO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WorkoutTemplateServiceImpl implements WorkoutTemplateService {
    private final WorkoutTemplateMapper workoutTemplateMapper;
    private final WorkoutTemplateItemMapper workoutTemplateItemMapper;
    private final BodyPartMapper bodyPartMapper;
    private final ObjectMapper objectMapper;

    @Override
    public List<WorkoutTemplateVO> listSummaries() {
        List<WorkoutTemplate> templates = workoutTemplateMapper.selectList(
                new LambdaQueryWrapper<WorkoutTemplate>().orderByAsc(WorkoutTemplate::getSort)
        );
        return templates.stream().map(t -> {
            WorkoutTemplateVO vo = new WorkoutTemplateVO();
            vo.setCode(t.getCode());
            vo.setName(t.getName());
            return vo;
        }).toList();
    }

    @Override
    public WorkoutTemplateVO getByCode(String code) {
        WorkoutTemplate template = workoutTemplateMapper.selectOne(
                new LambdaQueryWrapper<WorkoutTemplate>().eq(WorkoutTemplate::getCode, code).last("LIMIT 1")
        );
        if (template == null) {
            throw new BusinessException("训练模板不存在");
        }
        List<WorkoutTemplateItem> items = workoutTemplateItemMapper.selectList(
                new LambdaQueryWrapper<WorkoutTemplateItem>()
                        .eq(WorkoutTemplateItem::getTemplateId, template.getId())
                        .orderByAsc(WorkoutTemplateItem::getSort)
        );
        Map<String, String> partNames = loadBodyPartNames();
        WorkoutTemplateVO vo = new WorkoutTemplateVO();
        vo.setCode(template.getCode());
        vo.setName(template.getName());
        vo.setItems(items.stream().map(item -> toItemVO(item, partNames)).collect(Collectors.toList()));
        return vo;
    }

    private WorkoutTemplateItemVO toItemVO(WorkoutTemplateItem item, Map<String, String> partNames) {
        WorkoutTemplateItemVO vo = new WorkoutTemplateItemVO();
        vo.setBodyPartCode(item.getBodyPartCode());
        vo.setBodyPartName(partNames.getOrDefault(item.getBodyPartCode(), item.getBodyPartCode()));
        vo.setActionName(item.getActionName());
        try {
            vo.setSetDetails(objectMapper.readValue(item.getSetDetails(), new TypeReference<List<WorkoutSetVO>>() {
            }));
        } catch (JsonProcessingException e) {
            throw new BusinessException("模板数据解析失败");
        }
        return vo;
    }

    private Map<String, String> loadBodyPartNames() {
        Map<String, String> map = new HashMap<>();
        bodyPartMapper.selectList(new LambdaQueryWrapper<>()).forEach(p -> map.put(p.getCode(), p.getName()));
        return map;
    }
}
