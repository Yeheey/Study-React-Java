package com.student.manager.dto;

import lombok.Builder;
import lombok.Data;

import java.util.Set;

/**
 * 登录响应 DTO（登录成功后返回给前端的数据）
 *
 * 【@Builder 注解】
 * Lombok 提供的建造者模式注解，允许用链式调用创建对象：
 *   LoginResponse.builder().token("xxx").username("admin").build()
 * 类似前端中的对象展开 { ...defaults, ...overrides }
 *
 * 【Set<String> permissions】
 * 用户的权限标识集合，如 ["system:user:list", "system:user:add", "student:list"]
 * 前端拿到后用于：
 *   - 动态生成菜单（根据权限过滤侧边栏）
 *   - 按钮级权限控制（有 "system:user:add" 才显示"新增"按钮）
 */
@Data
@Builder
public class LoginResponse {
    /** JWT 令牌，前端存储到 localStorage/cookie，后续请求放在 Authorization 头中 */
    private String token;
    /** 用户名 */
    private String username;
    /** 昵称 */
    private String nickname;
    /** 头像 URL */
    private String avatar;
    /** 权限标识集合 */
    private Set<String> permissions;
}
