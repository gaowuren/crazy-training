package com.example.fitness.exercise.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.fitness.exercise.entity.BodyPart;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BodyPartMapper extends BaseMapper<BodyPart> {
}
