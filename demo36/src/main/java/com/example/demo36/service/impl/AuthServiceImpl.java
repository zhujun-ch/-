package com.example.demo36.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.demo36.dto.LoginVO;
import com.example.demo36.entity.RedisUserInfo;
import com.example.demo36.entity.SysUser;
import com.example.demo36.exception.BizException;
import com.example.demo36.mapper.SysUserMapper;
import com.example.demo36.service.AuthService;
import com.example.demo36.util.JwtTokenUtil;
import com.example.demo36.util.MD5Util;
import com.example.demo36.util.RedisUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 认证服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper sysUserMapper;
    private final JwtTokenUtil jwtTokenUtil;
    private final RedisUtil redisUtil;

    /** Token过期时间（秒）- 24小时 */
    private static final long TOKEN_EXPIRE_TIME = 24 * 60 * 60;

    @Override
    public LoginVO login(String username, String password) {
        // 查询用户
        QueryWrapper<SysUser> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        SysUser user = sysUserMapper.selectOne(queryWrapper);

        // 验证用户是否存在
        if (user == null) {
            throw BizException.unauthorized("用户名或密码错误");
        }

        // 验证密码
        if (!MD5Util.verify(password, user.getPassword())) {
            throw BizException.unauthorized("用户名或密码错误");
        }

        // 验证状态
        if (user.getStatus() == null || user.getStatus() == 0) {
            throw BizException.forbidden("账号已被禁用");
        }

        // 生成 Token
        String token = jwtTokenUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

        // 将Token和用户信息存入Redis
        RedisUserInfo redisUserInfo = new RedisUserInfo(user.getId(), user.getUsername(), user.getRole());
        redisUtil.setToken(token, redisUserInfo, TOKEN_EXPIRE_TIME);

        log.info("用户登录成功: username={}", username);

        return LoginVO.builder()
                .token(token)
                .tokenHead("Bearer ")
                .expiresIn(TOKEN_EXPIRE_TIME)
                .userId(user.getId())
                .username(user.getUsername())
                .role(user.getRole())
                .avatar(user.getAvatar())
                .build();
    }

    @Override
    public boolean register(String username, String password) {
        // 检查用户名是否已存在
        QueryWrapper<SysUser> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        SysUser existUser = sysUserMapper.selectOne(queryWrapper);

        if (existUser != null) {
            throw BizException.badRequest("用户名已存在");
        }

        // 创建新用户
        SysUser newUser = new SysUser();
        newUser.setUsername(username);
        newUser.setPassword(MD5Util.encrypt(password));
        newUser.setRole("USER");
        newUser.setStatus(1);
        newUser.setCreatedTime(LocalDateTime.now());

        int result = sysUserMapper.insert(newUser);

        if (result > 0) {
            log.info("用户注册成功: username={}", username);
            return true;
        }
        return false;
    }

    @Override
    public boolean logout(String token) {
        Boolean deleted = redisUtil.deleteToken(token);
        if (deleted != null && deleted) {
            log.info("用户登出成功");
            return true;
        }
        return false;
    }

    @Override
    public boolean validateToken(String token) {
        // 验证JWT格式
        boolean isValidJwt = jwtTokenUtil.validateToken(token);
        // 验证Redis中是否存在
        boolean existsInRedis = redisUtil.hasToken(token);
        return isValidJwt && existsInRedis;
    }
}
