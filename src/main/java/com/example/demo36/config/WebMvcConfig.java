package com.example.demo36.config;

import com.example.demo36.interceptor.JwtAuthenticationInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;
import java.nio.file.Paths;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private JwtAuthenticationInterceptor jwtAuthenticationInterceptor;

    @Value("${upload.filePath:D:/img}")
    private String uploadFilePath;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册JWT拦截器，拦截/api/开头的请求（但排除登录、注册等公开接口）
        registry.addInterceptor(jwtAuthenticationInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/auth/login",
                        "/api/auth/register",
                        "/api/auth/generate",
                        "/api/auth/fixed",
                        "/api/auth/validate",
                        "/api/upload/**",
                        "/swagger-ui/**",
                        "/swagger-resources/**",
                        "/v2/api-docs",
                        "/v3/api-docs/**",
                        "/webjars/**",
                        "/images/**"
                );
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // 配置跨域支持
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 先去除首尾空格，再处理路径分隔符
        String filePath = uploadFilePath.trim();
        filePath = StringUtils.trimTrailingCharacter(
                StringUtils.trimLeadingCharacter(filePath, '/'), '/');
        // 使用toUri()生成正确的file: URI格式
        String resourceLocation = Paths.get(filePath).toUri().toString();
        registry.addResourceHandler("/images/**")
                .addResourceLocations(resourceLocation);
        System.out.println("Static resource handler configured: /images/** -> " + resourceLocation);
    }
}