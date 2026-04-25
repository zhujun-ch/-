package com.example.demo36.service;

import com.example.demo36.dto.LoginVO;

/**
 * 认证服务接口
 */
public interface AuthService {

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 登录响应包含 Token
     */
    LoginVO login(String username, String password);

    /**
     * 用户注册
     * @param username 用户名
     * @param password 密码
     * @return 是否注册成功
     */
    boolean register(String username, String password);

    /**
     * 用户登出
     * @param token 访问令牌
     * @return 是否登出成功
     */
    boolean logout(String token);

    /**
     * 验证 Token 是否有效
     * @param token 访问令牌
     * @return 是否有效
     */
    boolean validateToken(String token);
}
