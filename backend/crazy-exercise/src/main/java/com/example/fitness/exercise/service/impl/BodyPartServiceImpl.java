package com.example.fitness.exercise.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.fitness.exercise.entity.BodyPart;
import com.example.fitness.exercise.mapper.BodyPartMapper;
import com.example.fitness.exercise.service.BodyPartService;
import com.example.fitness.exercise.vo.BodyPartVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BodyPartServiceImpl implements BodyPartService {
    private final BodyPartMapper bodyPartMapper;

    @Override
    public List<BodyPartVO> listAll() {
        return bodyPartMapper.selectList(
                new LambdaQueryWrapper<BodyPart>().orderByAsc(BodyPart::getSort).orderByAsc(BodyPart::getId)
        ).stream().map(part -> {
            BodyPartVO vo = new BodyPartVO();
            vo.setCode(part.getCode());
            vo.setName(part.getName());
            return vo;
        }).toList();
    }

    @Override
    public Map<String, String> nameMap() {
        Map<String, String> map = new HashMap<>();
        bodyPartMapper.selectList(new LambdaQueryWrapper<>()).forEach(p -> map.put(p.getCode(), p.getName()));
        return map;
    }

    @Override
    public boolean exists(String code) {
        return bodyPartMapper.selectCount(new LambdaQueryWrapper<BodyPart>().eq(BodyPart::getCode, code)) > 0;
    }
}
