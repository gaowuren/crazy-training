package com.example.fitness.workout.controller;

import com.example.fitness.common.ApiResponse;
import com.example.fitness.common.UserContext;
import com.example.fitness.workout.service.StatsService;
import com.example.fitness.workout.vo.StatsOverviewVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/stats")
@RequiredArgsConstructor
public class StatsController {
    private final StatsService statsService;

    @GetMapping("/overview")
    public ApiResponse<StatsOverviewVO> overview(@RequestParam(defaultValue = "week") String range) {
        return ApiResponse.success(statsService.overview(range, UserContext.requireUserId()));
    }

    @GetMapping("/today")
    public ApiResponse<StatsOverviewVO> today() {
        return ApiResponse.success(statsService.today(UserContext.requireUserId()));
    }
}
