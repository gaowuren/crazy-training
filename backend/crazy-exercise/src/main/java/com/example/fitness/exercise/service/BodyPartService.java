package com.example.fitness.exercise.service;
import com.example.fitness.exercise.vo.BodyPartVO;
import java.util.List;
import java.util.Map;
public interface BodyPartService {
    List<BodyPartVO> listAll();
    Map<String, String> nameMap();
    boolean exists(String code);
}
