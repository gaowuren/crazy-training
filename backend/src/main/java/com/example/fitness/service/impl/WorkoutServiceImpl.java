package com.example.fitness.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.fitness.common.BusinessException;
import com.example.fitness.dto.WorkoutCreateRequest;
import com.example.fitness.dto.WorkoutItemRequest;
import com.example.fitness.dto.WorkoutSetRequest;
import com.example.fitness.entity.BodyPart;
import com.example.fitness.entity.WorkoutItem;
import com.example.fitness.entity.WorkoutRecord;
import com.example.fitness.mapper.BodyPartMapper;
import com.example.fitness.service.ExercisePresetService;
import com.example.fitness.mapper.WorkoutItemMapper;
import com.example.fitness.mapper.WorkoutRecordMapper;
import com.example.fitness.service.WorkoutService;
import com.example.fitness.vo.WorkoutDetailVO;
import com.example.fitness.vo.WorkoutHistoryVO;
import com.example.fitness.vo.WorkoutItemVO;
import com.example.fitness.vo.WorkoutSetVO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WorkoutServiceImpl implements WorkoutService {
    private final WorkoutRecordMapper workoutRecordMapper;
    private final WorkoutItemMapper workoutItemMapper;
    private final BodyPartMapper bodyPartMapper;
    private final ExercisePresetService exercisePresetService;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public Long createWorkout(WorkoutCreateRequest request) {
        WorkoutRecord record = new WorkoutRecord();
        record.setName(request.getName());
        record.setDate(request.getDate());
        record.setCreatedAt(LocalDateTime.now());
        workoutRecordMapper.insert(record);

        for (WorkoutItemRequest itemRequest : request.getItems()) {
            if (itemRequest.getSetDetails() == null || itemRequest.getSetDetails().isEmpty()) {
                throw new BusinessException("每个动作至少需要填写一组");
            }
            BodyPart bodyPart = bodyPartMapper.selectOne(
                    new LambdaQueryWrapper<BodyPart>().eq(BodyPart::getCode, itemRequest.getBodyPartCode()).last("LIMIT 1")
            );
            if (bodyPart == null) {
                throw new BusinessException("训练部位不存在: " + itemRequest.getBodyPartCode());
            }
            if (!exercisePresetService.isValidAction(itemRequest.getBodyPartCode(), itemRequest.getActionName())) {
                throw new BusinessException("该部位不支持此动作: " + itemRequest.getActionName());
            }
            WorkoutItem item = new WorkoutItem();
            item.setRecordId(record.getId());
            item.setBodyPartCode(itemRequest.getBodyPartCode());
            item.setActionName(itemRequest.getActionName());
            item.setSetDetails(writeJson(itemRequest.getSetDetails()));
            workoutItemMapper.insert(item);
        }
        return record.getId();
    }

    @Override
    public WorkoutDetailVO getDetail(Long id) {
        WorkoutRecord record = workoutRecordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException("训练记录不存在");
        }
        List<WorkoutItem> items = workoutItemMapper.selectList(
                new LambdaQueryWrapper<WorkoutItem>().eq(WorkoutItem::getRecordId, id)
        );
        Map<String, String> bodyPartMap = loadBodyPartNameMap();
        WorkoutDetailVO detail = new WorkoutDetailVO();
        detail.setId(record.getId());
        detail.setName(record.getName());
        detail.setDate(record.getDate());
        detail.setItems(items.stream().map(item -> toVO(item, bodyPartMap)).collect(Collectors.toList()));
        return detail;
    }

    @Override
    @Transactional
    public void deleteWorkout(Long id) {
        int deleted = workoutRecordMapper.deleteById(id);
        if (deleted == 0) {
            throw new BusinessException("训练记录不存在");
        }
        workoutItemMapper.delete(new LambdaUpdateWrapper<WorkoutItem>().eq(WorkoutItem::getRecordId, id));
    }

    @Override
    public List<WorkoutHistoryVO> getHistory() {
        List<WorkoutRecord> records = workoutRecordMapper.selectList(
                new LambdaQueryWrapper<WorkoutRecord>()
                        .orderByDesc(WorkoutRecord::getDate)
                        .orderByDesc(WorkoutRecord::getId)
        );

        if (records.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> recordIds = records.stream().map(WorkoutRecord::getId).toList();
        List<WorkoutItem> items = workoutItemMapper.selectList(
                new LambdaQueryWrapper<WorkoutItem>().in(WorkoutItem::getRecordId, recordIds)
        );
        Map<Long, Long> countMap = items.stream()
                .collect(Collectors.groupingBy(WorkoutItem::getRecordId, Collectors.counting()));

        return records.stream().map(record -> {
            WorkoutHistoryVO vo = new WorkoutHistoryVO();
            vo.setId(record.getId());
            vo.setName(record.getName());
            vo.setDate(record.getDate());
            vo.setItemCount(countMap.getOrDefault(record.getId(), 0L).intValue());
            return vo;
        }).collect(Collectors.toList());
    }

    private WorkoutItemVO toVO(WorkoutItem item, Map<String, String> bodyPartMap) {
        WorkoutItemVO vo = new WorkoutItemVO();
        vo.setId(item.getId());
        vo.setBodyPartCode(item.getBodyPartCode());
        vo.setBodyPartName(bodyPartMap.getOrDefault(item.getBodyPartCode(), item.getBodyPartCode()));
        vo.setActionName(item.getActionName());
        List<WorkoutSetVO> setDetails = readJson(item.getSetDetails(), new TypeReference<List<WorkoutSetVO>>() {
        });
        vo.setSetDetails(setDetails);
        vo.setSets(setDetails.size());
        return vo;
    }

    private Map<String, String> loadBodyPartNameMap() {
        List<BodyPart> parts = bodyPartMapper.selectList(new LambdaQueryWrapper<BodyPart>());
        Map<String, String> map = new HashMap<>();
        for (BodyPart part : parts) {
            map.put(part.getCode(), part.getName());
        }
        return map;
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new BusinessException("JSON序列化失败");
        }
    }

    private <T> T readJson(String json, TypeReference<T> typeReference) {
        try {
            return objectMapper.readValue(json, typeReference);
        } catch (JsonProcessingException e) {
            throw new BusinessException("JSON反序列化失败");
        }
    }
}
