package com.example.fitness.workout.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.fitness.common.ApiResponse;
import com.example.fitness.common.BusinessException;
import com.example.fitness.workout.client.ExerciseClient;
import com.example.fitness.workout.entity.WorkoutItem;
import com.example.fitness.workout.entity.WorkoutRecord;
import com.example.fitness.workout.mapper.WorkoutItemMapper;
import com.example.fitness.workout.mapper.WorkoutRecordMapper;
import com.example.fitness.workout.service.StatsService;
import com.example.fitness.workout.vo.StatsOverviewVO;
import com.example.fitness.workout.vo.StatsTrendPointVO;
import com.example.fitness.workout.vo.WorkoutSetVO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 训练统计：按当前用户隔离；部位中文名通过 Feign 从 exercise-service 拉取。
 */
@Service
@RequiredArgsConstructor
public class StatsServiceImpl implements StatsService {
    private final WorkoutRecordMapper workoutRecordMapper;
    private final WorkoutItemMapper workoutItemMapper;
    private final ExerciseClient exerciseClient;
    private final ObjectMapper objectMapper;

    @Override
    public StatsOverviewVO overview(String range, Long userId) {
        LocalDate end = LocalDate.now();
        LocalDate start;
        if ("month".equalsIgnoreCase(range)) {
            start = end.minusDays(29);
        } else if ("week".equalsIgnoreCase(range)) {
            start = end.minusDays(6);
        } else {
            throw new BusinessException("range 仅支持 week 或 month");
        }
        return buildStats(range.toLowerCase(), start, end, userId);
    }

    @Override
    public StatsOverviewVO today(Long userId) {
        LocalDate today = LocalDate.now();
        return buildStats("today", today, today, userId);
    }

    private StatsOverviewVO buildStats(String range, LocalDate start, LocalDate end, Long userId) {
        List<WorkoutRecord> records = workoutRecordMapper.selectList(
                new LambdaQueryWrapper<WorkoutRecord>()
                        .eq(WorkoutRecord::getUserId, userId)
                        .ge(WorkoutRecord::getDate, start)
                        .le(WorkoutRecord::getDate, end)
                        .orderByAsc(WorkoutRecord::getDate)
        );
        Map<String, String> partNames = loadBodyPartNames();
        int totalSets = 0;
        BigDecimal totalVolume = BigDecimal.ZERO;
        Map<String, Integer> bodyPartSets = new HashMap<>();
        Map<String, BigDecimal> bodyPartVolume = new HashMap<>();
        Map<LocalDate, StatsTrendPointVO> trendMap = new LinkedHashMap<>();

        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            StatsTrendPointVO point = new StatsTrendPointVO();
            point.setDate(d);
            point.setWorkoutCount(0);
            point.setTotalSets(0);
            point.setTotalVolume(BigDecimal.ZERO);
            trendMap.put(d, point);
        }

        if (!records.isEmpty()) {
            List<Long> recordIds = records.stream().map(WorkoutRecord::getId).toList();
            List<WorkoutItem> items = workoutItemMapper.selectList(
                    new LambdaQueryWrapper<WorkoutItem>().in(WorkoutItem::getRecordId, recordIds)
            );
            Map<Long, LocalDate> recordDateMap = records.stream()
                    .collect(Collectors.toMap(WorkoutRecord::getId, WorkoutRecord::getDate));

            for (WorkoutRecord record : records) {
                StatsTrendPointVO point = trendMap.get(record.getDate());
                if (point != null) {
                    point.setWorkoutCount(point.getWorkoutCount() + 1);
                }
            }

            for (WorkoutItem item : items) {
                List<WorkoutSetVO> sets = parseSets(item.getSetDetails());
                LocalDate date = recordDateMap.get(item.getRecordId());
                StatsTrendPointVO point = date != null ? trendMap.get(date) : null;
                String partKey = partNames.getOrDefault(item.getBodyPartCode(), item.getBodyPartCode());

                for (WorkoutSetVO set : sets) {
                    totalSets++;
                    BigDecimal vol = BigDecimal.valueOf(set.getReps()).multiply(set.getWeight());
                    totalVolume = totalVolume.add(vol);
                    bodyPartSets.merge(partKey, 1, Integer::sum);
                    bodyPartVolume.merge(partKey, vol, BigDecimal::add);
                    if (point != null) {
                        point.setTotalSets(point.getTotalSets() + 1);
                        point.setTotalVolume(point.getTotalVolume().add(vol));
                    }
                }
            }
        }

        StatsOverviewVO vo = new StatsOverviewVO();
        vo.setRange(range);
        vo.setWorkoutCount(records.size());
        vo.setTotalSets(totalSets);
        vo.setTotalVolume(totalVolume);
        vo.setBodyPartSets(bodyPartSets);
        vo.setBodyPartVolume(bodyPartVolume);
        vo.setTrend(new ArrayList<>(trendMap.values()));
        return vo;
    }

    private List<WorkoutSetVO> parseSets(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<List<WorkoutSetVO>>() {});
        } catch (JsonProcessingException e) {
            return List.of();
        }
    }

    private Map<String, String> loadBodyPartNames() {
        try {
            ApiResponse<Map<String, String>> resp = exerciseClient.bodyPartNameMap();
            if (resp != null && resp.getData() != null) {
                return resp.getData();
            }
            return new HashMap<>();
        } catch (Exception e) {
            // 统计展示可降级为 code，避免整页失败
            return new HashMap<>();
        }
    }
}
