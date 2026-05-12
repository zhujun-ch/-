package com.example.demo36.controller;

import com.example.demo36.dto.LoginDTO;
import com.example.demo36.dto.LoginVO;
import com.example.demo36.dto.R;
import com.example.demo36.service.AuthService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 认证控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@Api(tags = "认证管理", description = "提供用户登录和 Token 管理功能")
@RequiredArgsConstructor
@Validated
public class AuthController {

    private final AuthService authService;

    @ApiOperation(value = "用户登录", notes = "根据用户名密码登录，验证成功后返回 Token")
    @PostMapping("/login")
    public R<LoginVO> login(
            @ApiParam(value = "用户名", required = true) @RequestParam String username,
            @ApiParam(value = "密码", required = true) @RequestParam String password) {

        LoginVO loginVO = authService.login(username, password);
        return R.ok("登录成功", loginVO);
    }

    @ApiOperation(value = "用户登录（JSON body）", notes = "根据用户名密码登录，验证成功后返回 Token")
    @PostMapping("/login/json")
    public R<LoginVO> loginJson(@Valid @RequestBody LoginDTO loginDTO) {
        LoginVO loginVO = authService.login(loginDTO.getUsername(), loginDTO.getPassword());
        return R.ok("登录成功", loginVO);
    }

    @ApiOperation(value = "用户注册", notes = "注册新用户")
    @PostMapping("/register")
    public R<Void> register(
            @ApiParam(value = "用户名", required = true) @RequestParam String username,
            @ApiParam(value = "密码", required = true) @RequestParam String password) {

        authService.register(username, password);
        return R.ok("注册成功", null);
    }

    @ApiOperation(value = "验证 Token", notes = "验证访问令牌是否有效")
    @GetMapping("/validate")
    public R<Void> validateToken(
            @ApiParam(value = "访问令牌", required = true) @RequestParam String token) {

        boolean isValid = authService.validateToken(token);
        if (isValid) {
            return R.ok("Token 有效", null);
        } else {
            return R.error(401, "Token 无效或已过期");
        }
    }

    @ApiOperation(value = "用户登出", notes = "删除Redis中的Token")
    @PostMapping("/logout")
    public R<Void> logout(
            @ApiParam(value = "访问令牌", required = true) @RequestParam String token) {

        boolean success = authService.logout(token);
        if (success) {
            return R.ok("登出成功", null);
        } else {
            return R.error(400, "Token无效或已过期");
        }
    }

    @ApiOperation(value = "获取当前用户信息", notes = "获取当前登录用户的信息")
    @GetMapping("/current")
    public R<LoginVO> getCurrentUser(
            @RequestAttribute("userId") Long userId,
            @RequestAttribute("username") String username,
            @RequestAttribute("role") String role) {

        LoginVO loginVO = LoginVO.builder()
                .userId(userId)
                .username(username)
                .role(role)
                .build();

        return R.ok(loginVO);
    }
}
