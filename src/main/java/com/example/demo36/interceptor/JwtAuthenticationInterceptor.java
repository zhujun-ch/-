package com.example.demo36.interceptor;

import com.example.demo36.entity.RedisUserInfo;
import com.example.demo36.util.JwtTokenUtil;
import com.example.demo36.util.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class JwtAuthenticationInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private RedisUtil redisUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 放行预检请求
        if ("OPTIONS".equals(request.getMethod())) {
            return true;
        }

        // 从请求头获取Token
        String token = extractToken(request);

        if (token == null || token.isEmpty()) {
            sendUnauthorizedResponse(response, "未提供认证令牌");
            return false;
        }

        // 验证JWT格式
        if (!jwtTokenUtil.validateToken(token)) {
            sendUnauthorizedResponse(response, "令牌无效或已过期");
            return false;
        }

        // 验证Redis中是否存在Token
        if (!redisUtil.hasToken(token)) {
            sendUnauthorizedResponse(response, "Token已失效，请重新登录");
            return false;
        }

        // 获取Redis中的用户信息
        RedisUserInfo userInfo = redisUtil.getTokenFromJson(token, RedisUserInfo.class);
        if (userInfo != null) {
            // 将用户信息存入请求属性，供后续使用
            request.setAttribute("userId", userInfo.getUserId());
            request.setAttribute("username", userInfo.getUsername());
            request.setAttribute("role", userInfo.getRole());
        } else {
            // 如果无法获取用户信息，从JWT中解析
            Long userId = jwtTokenUtil.getUserIdFromToken(token);
            String username = jwtTokenUtil.getUsernameFromToken(token);
            String role = jwtTokenUtil.getRoleFromToken(token);
            request.setAttribute("userId", userId);
            request.setAttribute("username", username);
            request.setAttribute("role", role);
        }

        return true;
    }

    /**
     * 从请求头提取Token（支持Bearer Token格式）
     */
    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        // 也支持从请求参数或Cookie中获取
        String paramToken = request.getParameter("token");
        if (paramToken != null && !paramToken.isEmpty()) {
            return paramToken;
        }
        return bearerToken;
    }

    /**
     * 发送未授权响应
     */
    private void sendUnauthorizedResponse(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"code\":401,\"message\":\"" + message + "\"}");
    }
}
