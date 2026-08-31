package com.example.fitness.workout.client;

import com.example.fitness.common.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

/**
 * 通过 OpenFeign 调用 exercise-service（服务名与 Nacos 注册名一致）。
 * <p>
 * 走内部接口 {@code /internal/**}，不经网关；服务间调用不携带用户 Token（校验动作属于主数据读）。
 */
@FeignClient(name = "exercise-service")
public interface ExerciseClient {

    @GetMapping("/internal/actions/validate")
    ApiResponse<Boolean> validateAction(@RequestParam("bodyPartCode") String bodyPartCode,
                                        @RequestParam("actionName") String actionName);

    @GetMapping("/internal/body-parts/map")
    ApiResponse<Map<String, String>> bodyPartNameMap();
}
