package com.student.manager.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

/**
 * CORS（跨域资源共享）配置类
 *
 * 【什么是 CORS？前端开发者应该很熟悉】
 * 前端运行在 http://localhost:5173（Vite 开发服务器）
 * 后端运行在 http://localhost:8080（Spring Boot 内嵌 Tomcat）
 * 端口不同 → 跨域 → 浏览器默认会阻止请求
 *
 * 解决方案有两种：
 *   1. 前端配置代理（vite.config.ts 中的 proxy）
 *   2. 后端配置 CORS 允许跨域（就是这个类做的事）
 *
 * 【CorsFilter】
 * Spring 提供的 CORS 过滤器，在每个响应中添加 CORS 相关的 HTTP 头：
 *   Access-Control-Allow-Origin: *       → 允许任何来源
 *   Access-Control-Allow-Methods: *      → 允许任何 HTTP 方法
 *   Access-Control-Allow-Headers: *      → 允许任何请求头
 *   Access-Control-Expose-Headers: Authorization → 允许前端读取 Authorization 响应头
 */
@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        // 允许所有来源（生产环境建议指定具体域名，如 "https://your-domain.com"）
        config.addAllowedOriginPattern("*");
        // 允许携带凭证（Cookie、Authorization 头）
        config.setAllowCredentials(true);
        // 允许所有 HTTP 方法（GET、POST、PUT、DELETE 等）
        config.addAllowedMethod("*");
        // 允许所有请求头
        config.addAllowedHeader("*");
        // 暴露 Authorization 头给前端（默认情况下前端 JS 无法读取这个响应头）
        config.addExposedHeader("Authorization");

        // 注册 CORS 配置到所有路径（/** 表示所有 URL）
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }
}
