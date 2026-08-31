package com.example.fitness.workout.service;
import com.example.fitness.workout.vo.StatsOverviewVO;
public interface StatsService {
    StatsOverviewVO overview(String range, Long userId);
    StatsOverviewVO today(Long userId);
}
