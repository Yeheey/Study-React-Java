package com.student.manager.config;

import com.student.manager.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security 安全配置类（整个安全体系的核心配置）
 *
 * 【对前端开发者来说，这个类相当于什么？】
 * 类似前端路由守卫（Router.beforeEach）+ 权限拦截器的后端版本：
 *   - 定义哪些路由不需要登录就能访问（白名单）
 *   - 定义 JWT 过滤器在请求链中的位置
 *   - 配置密码加密方式
 *
 * 【@Configuration】
 * 标记为配置类，Spring 启动时会加载这个类中所有 @Bean 方法
 * @Bean 方法的返回值会被注册为 Spring 容器管理的 Bean（单例）
 * 类似前端中 app.config(xxx) 注册全局配置
 *
 * 【@EnableWebSecurity】开启 Web 安全功能
 * 【@EnableMethodSecurity】开启方法级权限控制（支持 @PreAuthorize 注解）
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    /**
     * 配置安全过滤器链（核心配置）
     *
     * SecurityFilterChain 定义了请求的安全处理流程：
     * 请求 → CORS处理 → CSRF处理 → 认证过滤器 → 授权过滤器 → Controller
     *
     * 【各配置项详解】
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // 1. 禁用 CSRF（跨站请求伪造防护）
            // 因为使用 JWT 认证，不依赖 Cookie，所以不需要 CSRF 防护
            // CSRF 主要针对基于 Cookie 的认证方式
            .csrf(AbstractHttpConfigurer::disable)

            // 2. 设置会话策略为无状态（STATELESS）
            // 不使用 HttpSession 存储用户状态，完全依赖 JWT
            // 类似前端中不依赖 session/cookie，每次请求都带 token
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // 3. 配置 URL 访问规则
            .authorizeHttpRequests(auth -> auth
                // 以下路径不需要认证即可访问（白名单）
                .requestMatchers(
                    "/api/auth/login",      // 登录接口
                    "/api/auth/register",   // 注册接口
                    "/doc.html",            // Knife4j API 文档页面
                    "/webjars/**",          // 文档静态资源
                    "/v3/api-docs/**",      // OpenAPI 规范 JSON
                    "/swagger-ui/**",       // Swagger UI
                    "/favicon.ico"          // 网站图标
                ).permitAll()
                // 其他所有请求都需要认证（必须携带有效的 JWT）
                .anyRequest().authenticated()
            )
            // 4. 在 UsernamePasswordAuthenticationFilter 之前添加 JWT 过滤器
            // 这样每次请求先经过 JWT 过滤器解析 token，再进入 Controller
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * 密码编码器 Bean
     * BCrypt 是一种单向哈希算法，用于安全存储密码：
     *   - 注册时：BCrypt.encode("123456") → "$2a$10$xxx..."（存入数据库）
     *   - 登录时：BCrypt.matches("123456", "$2a$10$xxx...") → true/false
     * 即使数据库被拖，攻击者也无法还原出原始密码
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 认证管理器 Bean
     * 用于在登录时验证用户名和密码：
     *   authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password))
     * 内部会调用 UserDetailsServiceImpl.loadUserByUsername() 加载用户信息
     * 然后用 PasswordEncoder 验证密码是否匹配
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
