package com.example.fitness.workout.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.fitness.common.ApiResponse;
import com.example.fitness.common.BusinessException;
import com.example.fitness.workout.client.ExerciseClient;
import com.example.fitness.workout.dto.WorkoutCreateRequest;
import com.example.fitness.workout.dto.WorkoutItemRequest;
import com.example.fitness.workout.entity.WorkoutItem;
import com.example.fitness.workout.entity.WorkoutRecord;
import com.example.fitness.workout.mapper.WorkoutItemMapper;
import com.example.fitness.workout.mapper.WorkoutRecordMapper;
import com.example.fitness.workout.service.WorkoutService;
import com.example.fitness.workout.vo.WorkoutDetailVO;
import com.example.fitness.workout.vo.WorkoutHistoryVO;
import com.example.fitness.workout.vo.WorkoutItemVO;
import com.example.fitness.workout.vo.WorkoutSetVO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 训练 CRUD：写入时绑定 userId；创建前经 Feign 校验部位/动作是否存在于 exercise-service。
 */
@Service
@RequiredArgsConstructor
public class WorkoutServiceImpl implements WorkoutService {
    private final WorkoutRecordMapper workoutRecordMapper;
    private final WorkoutItemMapper workoutItemMapper;
    private final ExerciseClient exerciseClient;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public Long createWorkout(WorkoutCreateRequest request, Long userId) {
        WorkoutRecord record = new WorkoutRecord();
        record.setUserId(userId);
        record.setName(request.getName());
        record.setDate(request.getDate());
        record.setCreatedAt(LocalDateTime.now());
        workoutRecordMapper.insert(record);

        Map<String, String> bodyPartMap = loadBodyPartNameMap();
        for (WorkoutItemRequest itemRequest : request.getItems()) {
            if (itemRequest.getSetDetails() == null || itemRequest.getSetDetails().isEmpty()) {
                throw new BusinessException("每个动作至少需要填写一组");
            }
            if (!bodyPartMap.containsKey(itemRequest.getBodyPartCode())) {
                throw new BusinessException("训练部位不存在: " + itemRequest.getBodyPartCode());
            }
            ApiResponse<Boolean> valid = exerciseClient.validateAction(itemRequest.getBodyPartCode(), itemRequest.getActionName());
            if (valid == null || valid.getData() == null || !valid.getData()) {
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
    public WorkoutDetailVO getDetail(Long id, Long userId) {
        WorkoutRecord record = requireOwned(id, userId);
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
    public void deleteWorkout(Long id, Long userId) {
        requireOwned(id, userId);
        workoutRecordMapper.deleteById(id);
        workoutItemMapper.delete(new LambdaUpdateWrapper<WorkoutItem>().eq(WorkoutItem::getRecordId, id));
    }

    @Override
    public List<WorkoutHistoryVO> getHistory(Long userId) {
        List<WorkoutRecord> records = workoutRecordMapper.selectList(
                new LambdaQueryWrapper<WorkoutRecord>()
                        .eq(WorkoutRecord::getUserId, userId)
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

    private WorkoutRecord requireOwned(Long id, Long userId) {
        WorkoutRecord record = workoutRecordMapper.selectById(id);
        if (record == null || !userId.equals(record.getUserId())) {
            throw new BusinessException("训练记录不存在");
        }
        return record;
    }

    private WorkoutItemVO toVO(WorkoutItem item, Map<String, String> bodyPartMap) {
        WorkoutItemVO vo = new WorkoutItemVO();
        vo.setId(item.getId());
        vo.setBodyPartCode(item.getBodyPartCode());
        vo.setBodyPartName(bodyPartMap.getOrDefault(item.getBodyPartCode(), item.getBodyPartCode()));
        vo.setActionName(item.getActionName());
        List<WorkoutSetVO> setDetails = readJson(item.getSetDetails(), new TypeReference<List<WorkoutSetVO>>() {});
        vo.setSetDetails(setDetails);
        vo.setSets(setDetails.size());
        return vo;
    }

    private Map<String, String> loadBodyPartNameMap() {
        try {
            ApiResponse<Map<String, String>> resp = exerciseClient.bodyPartNameMap();
            if (resp != null && resp.getData() != null) {
                return resp.getData();
            }
            throw new BusinessException("动作服务返回空的部位数据");
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("动作服务不可用，请稍后重试");
        }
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
