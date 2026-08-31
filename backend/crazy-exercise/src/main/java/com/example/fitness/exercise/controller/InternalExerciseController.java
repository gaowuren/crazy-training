package com.example.fitness.exercise.controller;

import com.example.fitness.common.ApiResponse;
import com.example.fitness.exercise.service.BodyPartService;
import com.example.fitness.exercise.service.ExercisePresetService;
import com.example.fitness.exercise.vo.BodyPartVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 服务间内部 API，供 workout 等通过 Feign 调用。
 * <p>
 * 路径 /internal/** 未注册到网关路由，不应对公网暴露；生产环境应限制内网或加内部 Token。
 */
@RestController
@RequestMapping("/internal")
@RequiredArgsConstructor
public class InternalExerciseController {
    private final ExercisePresetService exercisePresetService;
    private final BodyPartService bodyPartService;

    @GetMapping("/actions/validate")
    public ApiResponse<Boolean> validate(@RequestParam String bodyPartCode, @RequestParam String actionName) {
        return ApiResponse.success(exercisePresetService.isValidAction(bodyPartCode, actionName));
    }

    @GetMapping("/body-parts/map")
    public ApiResponse<Map<String, String>> bodyPartMap() {
        return ApiResponse.success(bodyPartService.nameMap());
    }

    @GetMapping("/body-parts")
    public ApiResponse<List<BodyPartVO>> bodyParts() {
        return ApiResponse.success(bodyPartService.listAll());
    }
}
