package com.example.demo36.contorller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.demo36.entity.SysUser;
import com.example.demo36.mapper.SysUserMapper;
import com.example.demo36.util.JwtTokenUtil;
import com.example.demo36.util.MD5Util;
import com.example.demo36.entity.RedisUserInfo;
import com.example.demo36.util.RedisUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Api(tags = "认证管理", description = "提供用户登录和 Token 管理功能")
public class AuthController {

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private RedisUtil redisUtil;

    // Token过期时间（秒）- 24小时
    private static final long TOKEN_EXPIRE_TIME = 24 * 60 * 60;

    @ApiOperation(value = "用户登录", notes = "根据用户名密码登录，验证成功后返回 Token")
    @PostMapping("/login")
    public Map<String, Object> login(
            @ApiParam(value = "用户名", required = true) @RequestParam String username,
            @ApiParam(value = "密码", required = true) @RequestParam String password) {

        Map<String, Object> result = new HashMap<>();

        // 查询用户
        QueryWrapper<SysUser> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        SysUser user = sysUserMapper.selectOne(queryWrapper);

        // 验证用户是否存在
        if (user == null) {
            result.put("code", 401);
            result.put("message", "用户名或密码错误");
            return result;
        }

        // 验证密码
        if (!MD5Util.verify(password, user.getPassword())) {
            result.put("code", 401);
            result.put("message", "用户名或密码错误");
            return result;
        }

        // 验证状态
        if (user.getStatus() == null || user.getStatus() == 0) {
            result.put("code", 403);
            result.put("message", "账号已被禁用");
            return result;
        }

        // 生成 Token
        String token = jwtTokenUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

        // 将Token和用户信息存入Redis
        RedisUserInfo redisUserInfo = new RedisUserInfo(user.getId(), user.getUsername(), user.getRole());
        redisUtil.setToken(token, redisUserInfo, TOKEN_EXPIRE_TIME);

        result.put("code", 200);
        result.put("message", "登录成功");
        result.put("data", new HashMap<String, Object>() {{
            put("token", token);
            put("tokenHead", "Bearer ");
            put("expiresIn", TOKEN_EXPIRE_TIME);
            put("userId", user.getId());
            put("username", user.getUsername());
            put("role", user.getRole());
        }});

        return result;
    }

    @ApiOperation(value = "用户注册", notes = "注册新用户")
    @PostMapping("/register")
    public Map<String, Object> register(
            @ApiParam(value = "用户名", required = true) @RequestParam String username,
            @ApiParam(value = "密码", required = true) @RequestParam String password) {

        Map<String, Object> result = new HashMap<>();

        // 检查用户名是否已存在
        QueryWrapper<SysUser> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        SysUser existUser = sysUserMapper.selectOne(queryWrapper);

        if (existUser != null) {
            result.put("code", 400);
            result.put("message", "用户名已存在");
            return result;
        }

        // 创建新用户
        SysUser newUser = new SysUser();
        newUser.setUsername(username);
        newUser.setPassword(MD5Util.encrypt(password));
        newUser.setRole("USER");
        newUser.setStatus(1);

        sysUserMapper.insert(newUser);

        result.put("code", 200);
        result.put("message", "注册成功");
        return result;
    }

    @ApiOperation(value = "生成 Token", notes = "直接生成访问令牌，无需登录")
    @GetMapping("/generate")
    public Map<String, Object> generateToken(
            @ApiParam(value = "用户 ID", defaultValue = "1") @RequestParam(defaultValue = "1") Long userId,
            @ApiParam(value = "用户名", defaultValue = "admin") @RequestParam(defaultValue = "admin") String username,
            @ApiParam(value = "角色", defaultValue = "ADMIN") @RequestParam(defaultValue = "ADMIN") String role) {

        Map<String, Object> result = new HashMap<>();
        String token = jwtTokenUtil.generateToken(userId, username, role);

        result.put("code", 200);
        result.put("message", "Token 生成成功");
        result.put("data", new HashMap<String, Object>() {{
            put("token", token);
            put("tokenHead", "Bearer ");
            put("expiresIn", 86400);
            put("username", username);
            put("role", role);
        }});

        return result;
    }

    @ApiOperation(value = "获取固定测试 Token", notes = "返回一个固定的测试用 Token")
    @GetMapping("/fixed")
    public Map<String, Object> getFixedToken() {
        Map<String, Object> result = new HashMap<>();

        String fixedToken = jwtTokenUtil.generateToken(1L, "admin", "ADMIN");

        result.put("code", 200);
        result.put("message", "固定 Token 获取成功");
        result.put("data", new HashMap<String, Object>() {{
            put("token", fixedToken);
            put("tokenHead", "Bearer ");
            put("username", "admin");
            put("role", "ADMIN");
            put("note", "这是一个固定的测试 Token，可直接使用");
        }});

        return result;
    }

    @ApiOperation(value = "验证 Token", notes = "验证访问令牌是否有效（同时验证JWT和Redis）")
    @GetMapping("/validate")
    public Map<String, Object> validateToken(
            @ApiParam(value = "访问令牌", required = true) @RequestParam String token) {

        Map<String, Object> result = new HashMap<>();

        // 验证JWT格式
        boolean isValidJwt = jwtTokenUtil.validateToken(token);
        // 验证Redis中是否存在
        boolean existsInRedis = redisUtil.hasToken(token);

        boolean isValid = isValidJwt && existsInRedis;

        result.put("valid", isValid);
        if (isValid) {
            RedisUserInfo userInfo = redisUtil.getTokenFromJson(token, RedisUserInfo.class);
            if (userInfo != null) {
                result.put("userId", userInfo.getUserId());
                result.put("username", userInfo.getUsername());
                result.put("role", userInfo.getRole());
            } else {
                result.put("userId", jwtTokenUtil.getUserIdFromToken(token));
                result.put("username", jwtTokenUtil.getUsernameFromToken(token));
            }
            result.put("message", "Token 有效");
        } else {
            result.put("message", existsInRedis ? "Token 已过期" : "Token 不存在或已失效");
        }

        return result;
    }

    @ApiOperation(value = "用户登出", notes = "删除Redis中的Token")
    @PostMapping("/logout")
    public Map<String, Object> logout(
            @ApiParam(value = "访问令牌", required = true) @RequestParam String token) {

        Map<String, Object> result = new HashMap<>();

        Boolean deleted = redisUtil.deleteToken(token);

        if (deleted) {
            result.put("code", 200);
            result.put("message", "登出成功");
        } else {
            result.put("code", 400);
            result.put("message", "Token无效或已过期");
        }

        return result;
    }
}
