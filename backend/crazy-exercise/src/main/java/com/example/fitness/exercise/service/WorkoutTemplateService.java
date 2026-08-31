package com.example.fitness.exercise.service;
import com.example.fitness.exercise.vo.WorkoutTemplateVO;
import java.util.List;
public interface WorkoutTemplateService {
    List<WorkoutTemplateVO> listSummaries();
    WorkoutTemplateVO getByCode(String code);
}
