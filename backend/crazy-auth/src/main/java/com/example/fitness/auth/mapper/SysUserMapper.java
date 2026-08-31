package com.example.fitness.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.fitness.auth.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
}
