package com.example.demo36.config;

import com.example.demo36.interceptor.JwtInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private JwtInterceptor jwtInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                // 拦截 /api/worker/** 和其他需要授权的接口
                .addPathPatterns("/api/worker/**")
                // 排除不需要拦截的接口（如登录、注册、Swagger等）
                .excludePathPatterns(
                        "/api/auth/login",
                        "/api/auth/register",
                        "/api/auth/generate",
                        "/api/auth/fixed",
                        "/api/auth/validate",
                        "/swagger-ui/**",
                        "/swagger-resources/**",
                        "/v2/api-docs",
                        "/v3/api-docs/**",
                        "/webjars/**",
                        "/hello",
                        "/user",
                        "/save_user",
                        "/html"
                );
    }
}