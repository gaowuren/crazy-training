package com.example.fitness.exercise.controller;

import com.example.fitness.common.ApiResponse;
import com.example.fitness.exercise.service.BodyPartService;
import com.example.fitness.exercise.vo.BodyPartVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/body-parts")
@RequiredArgsConstructor
public class BodyPartController {
    private final BodyPartService bodyPartService;

    @GetMapping
    public ApiResponse<List<BodyPartVO>> list() {
        return ApiResponse.success(bodyPartService.listAll());
    }
}
