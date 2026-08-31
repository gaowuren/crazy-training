package com.example.fitness.workout.vo;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
@Data
public class StatsOverviewVO {
    private String range;
    private Integer workoutCount;
    private Integer totalSets;
    private BigDecimal totalVolume;
    private Map<String, Integer> bodyPartSets;
    private Map<String, BigDecimal> bodyPartVolume;
    private List<StatsTrendPointVO> trend;
}
