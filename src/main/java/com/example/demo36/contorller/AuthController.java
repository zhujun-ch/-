package com.example.demo36.contorller;

import com.example.demo36.util.JwtTokenUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/token")
@Api(tags = "Token 管理", description = "提供 Token 生成和验证功能")
public class AuthController {

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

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

    @ApiOperation(value = "验证 Token", notes = "验证访问令牌是否有效")
    @GetMapping("/validate")
    public Map<String, Object> validateToken(
            @ApiParam(value = "访问令牌", required = true) @RequestParam String token) {

        Map<String, Object> result = new HashMap<>();
        boolean isValid = jwtTokenUtil.validateToken(token);

        result.put("valid", isValid);
        if (isValid) {
            result.put("userId", jwtTokenUtil.getUserIdFromToken(token));
            result.put("username", jwtTokenUtil.getUsernameFromToken(token));
            result.put("message", "Token 有效");
        } else {
            result.put("message", "Token 无效或已过期");
        }

        return result;
    }
}
