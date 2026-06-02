package com.example.fitness.service;

import com.example.fitness.vo.WorkoutTemplateVO;

import java.util.List;

public interface WorkoutTemplateService {
    List<WorkoutTemplateVO> listSummaries();

    WorkoutTemplateVO getByCode(String code);
}
