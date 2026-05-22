package com.example.fitness.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.fitness.entity.BodyPart;
import com.example.fitness.mapper.BodyPartMapper;
import com.example.fitness.service.BodyPartService;
import com.example.fitness.vo.BodyPartVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BodyPartServiceImpl implements BodyPartService {
    private final BodyPartMapper bodyPartMapper;

    @Override
    public List<BodyPartVO> listAll() {
        List<BodyPart> parts = bodyPartMapper.selectList(
                new LambdaQueryWrapper<BodyPart>().orderByAsc(BodyPart::getSort).orderByAsc(BodyPart::getId)
        );
        return parts.stream().map(part -> {
            BodyPartVO vo = new BodyPartVO();
            vo.setCode(part.getCode());
            vo.setName(part.getName());
            return vo;
        }).toList();
    }
}
