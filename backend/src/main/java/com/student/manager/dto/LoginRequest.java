package com.student.manager.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 登录请求 DTO（Data Transfer Object，数据传输对象）
 *
 * 【DTO vs Entity】
 * - Entity（实体类）：和数据库表一一对应，包含所有字段
 * - DTO：只包含前端传过来的参数，用于接收请求数据
 *
 * 为什么不直接用 Entity 接收？
 * 1. 安全性：Entity 有 password 等敏感字段，不应该让前端传入
 * 2. 精确性：DTO 只定义需要的字段，多余的字段会被忽略
 * 3. 校验：DTO 上可以加校验注解，Entity 不加
 *
 * 【@NotBlank 校验注解】
 * 类似前端表单校验中的 required + trim，确保字段不为空且不为纯空格
 * 配合 Controller 中的 @Valid 注解使用，校验失败会自动触发 MethodArgumentNotValidException
 * 被 GlobalExceptionHandler 捕获并返回 400 错误
 */
@Data
public class LoginRequest {
    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;
}
