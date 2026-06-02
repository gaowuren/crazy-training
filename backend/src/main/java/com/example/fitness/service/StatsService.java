package com.example.fitness.service;

import com.example.fitness.vo.StatsOverviewVO;

public interface StatsService {
    StatsOverviewVO overview(String range);

    StatsOverviewVO today();
}
