package com.example.fitness.auth.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.fitness.auth.dto.AuthResponse;
import com.example.fitness.auth.dto.LoginRequest;
import com.example.fitness.auth.dto.RegisterRequest;
import com.example.fitness.auth.entity.SysUser;
import com.example.fitness.auth.mapper.SysUserMapper;
import com.example.fitness.common.BusinessException;
import com.example.fitness.common.JwtUtils;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * 注册 / 登录发 JWT，并把「当前有效 Token」写入 Redis（学习用会话缓存）。
 * <p>
 * 说明：网关当前以 JWT 签名校验为主；Redis 键 {@code auth:token:{userId}} 便于后续做登出吊销或强制下线扩展。
 * 启动时若无 demo 用户会自动种子账号 demo/demo123。
 */
@Service
@RequiredArgsConstructor
public class AuthService {
    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;
    private final StringRedisTemplate stringRedisTemplate;

    @Value("${jwt.secret}")
    private String jwtSecret;
    @Value("${jwt.expire-ms:86400000}")
    private long jwtExpireMs;

    private JwtUtils jwtUtils;

    @PostConstruct
    public void init() {
        jwtUtils = new JwtUtils(jwtSecret, jwtExpireMs);
        ensureDemoUser();
    }

    private void ensureDemoUser() {
        Long count = sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, "demo"));
        if (count == null || count == 0) {
            SysUser user = new SysUser();
            user.setUsername("demo");
            user.setPassword(passwordEncoder.encode("demo123"));
            user.setNickname("演示用户");
            user.setCreatedAt(LocalDateTime.now());
            sysUserMapper.insert(user);
        }
    }

    public AuthResponse register(RegisterRequest request) {
        Long exists = sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, request.getUsername()));
        if (exists != null && exists > 0) {
            throw new BusinessException("用户名已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname() == null || request.getNickname().isBlank()
                ? request.getUsername() : request.getNickname());
        user.setCreatedAt(LocalDateTime.now());
        sysUserMapper.insert(user);
        return issueToken(user);
    }

    public AuthResponse login(LoginRequest request) {
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, request.getUsername())
                .last("LIMIT 1"));
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        return issueToken(user);
    }

    public AuthResponse profile(Long userId) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        String token = stringRedisTemplate.opsForValue().get(tokenKey(userId));
        return new AuthResponse(token, user.getId(), user.getUsername(), user.getNickname());
    }

    private AuthResponse issueToken(SysUser user) {
        String token = jwtUtils.createToken(user.getId(), user.getUsername());
        stringRedisTemplate.opsForValue().set(tokenKey(user.getId()), token, Duration.ofMillis(jwtExpireMs));
        return new AuthResponse(token, user.getId(), user.getUsername(), user.getNickname());
    }

    private String tokenKey(Long userId) {
        return "auth:token:" + userId;
    }
}
