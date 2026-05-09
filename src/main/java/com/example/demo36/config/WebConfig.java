package com.example.demo36.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置 - 已废弃，使用 WebMvcConfig 统一配置
 */
@Configuration
@Deprecated
public class WebConfig implements WebMvcConfigurer {
    // JwtInterceptor 已迁移到 WebMvcConfig
    // 此配置类仅保留以避免其他代码引用报错
}