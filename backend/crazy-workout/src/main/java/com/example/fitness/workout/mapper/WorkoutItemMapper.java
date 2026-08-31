package com.example.fitness.workout.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.fitness.workout.entity.WorkoutItem;
import org.apache.ibatis.annotations.Mapper;
@Mapper
public interface WorkoutItemMapper extends BaseMapper<WorkoutItem> {}
