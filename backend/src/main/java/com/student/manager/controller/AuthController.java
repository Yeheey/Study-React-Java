package com.student.manager.controller;

import com.student.manager.common.Result;
import com.student.manager.dto.LoginRequest;
import com.student.manager.dto.LoginResponse;
import com.student.manager.entity.SysUser;
import com.student.manager.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器（处理登录、获取用户信息、退出等请求）
 *
 * 【Controller 层是什么？对前端开发者怎么理解？】
 * Controller 相当于前端中的 API 路由处理器（如 Express 的 app.post('/login', handler)）
 * 它负责：
 *   1. 接收 HTTP 请求（解析 URL 参数、请求体、请求头）
 *   2. 调用 Service 层处理业务逻辑
 *   3. 返回统一格式的响应（Result<T>）
 *
 * Controller 不包含业务逻辑，只做"请求转发"
 * 类似前端中的：
 *   const login = async (req, res) => {
 *     const result = await authService.login(req.body)  // 调用 service
 *     res.json({ code: 200, data: result })             // 返回统一格式
 *   }
 *
 * 【@RestController】
 * = @Controller + @ResponseBody
 * - @Controller：标记为 Spring MVC 控制器
 * - @ResponseBody：方法返回值自动序列化为 JSON（类似 res.json()）
 *
 * 【@RequestMapping("/api/auth")】
 * 设置这个控制器下所有接口的 URL 前缀
 * 类似 Express 的 app.use('/api/auth', router)
 *
 * 【@Tag(name = "认证管理")】
 * Knife4j/Swagger 注解，用于生成 API 文档时的分组标签
 *
 * 【@RequiredArgsConstructor】
 * Lombok 注解，为 final 字段生成构造函数，Spring 自动注入 AuthService 实例
 */
@Tag(name = "认证管理")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * 登录接口
     * POST /api/auth/login
     * 请求体：{ "username": "admin", "password": "123456" }
     * 响应：{ "code": 200, "data": { "token": "xxx", "username": "admin", ... } }
     *
     * 【@PostMapping("/login")】映射 POST 请求到 /api/auth/login
     * 【@Valid】触发 LoginRequest 中的校验注解（@NotBlank 等）
     * 【@RequestBody】把请求体的 JSON 自动反序列化为 LoginRequest 对象
     * 【@Operation】Swagger 文档注解，描述接口功能
     */
    @Operation(summary = "登录")
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.ok(authService.login(request));
    }

    /**
     * 获取当前登录用户信息
     * GET /api/auth/info
     *
     * 【SecurityContextHolder】
     * Spring Security 的线程级上下文，存储当前请求的认证信息
     * JwtAuthenticationFilter 已经把用户信息存入了这里
     * auth.getName() 返回的是用户名（从 JWT 中解析出来的）
     *
     * 类似前端中从 store/getUser() 获取当前登录用户
     */
    @Operation(summary = "获取当前用户信息")
    @GetMapping("/info")
    public Result<SysUser> getUserInfo() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return Result.ok(authService.getUserInfo(auth.getName()));
    }

    /**
     * 退出登录
     * POST /api/auth/logout
     *
     * 由于使用 JWT（无状态令牌），后端不需要做任何清理
     * 前端只需删除本地存储的 token 即可
     * 这个接口主要是为了保持 RESTful 风格完整性
     */
    @Operation(summary = "退出登录")
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.ok();
    }
}
