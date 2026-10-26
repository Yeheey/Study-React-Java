package com.student.manager.security;

import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Set;

/**
 * Spring Security 用户信息实现类
 *
 * 【UserDetails 接口】
 * Spring Security 定义的核心接口，表示一个"可认证的用户"
 * 类似前端中的 UserInfo 接口，但多了权限相关的方法
 *
 * 我们的 SecurityUser 实现了这个接口，额外增加了：
 *   - id：数据库主键
 *   - permissions：权限标识集合（如 "system:user:list"）
 *   - status：用户状态（用于判断账号是否被禁用）
 *
 * 【@Data】
 * Lombok 注解，自动生成 getter/setter
 * 但 UserDetails 接口的方法已经手动实现了，所以 @Data 主要为其他字段生成 getter/setter
 */
@Data
public class SecurityUser implements UserDetails {
    private Long id;
    private String username;
    private String password;
    /** 用户状态：1=正常，0=禁用 */
    private Integer status;
    /** 权限标识集合，如 {"system:user:list", "student:add"} */
    private Set<String> permissions;
    /** Spring Security 的权限集合（GrantedAuthority 是框架要求的格式） */
    private Collection<? extends GrantedAuthority> authorities;

    /**
     * 获取权限集合
     * 返回的 authorities 包含角色和权限标识，用于 @PreAuthorize 注解做权限校验
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    /** 账号是否未过期 → 始终返回 true（不实现过期逻辑） */
    @Override
    public boolean isAccountNonExpired() { return true; }

    /**
     * 账号是否未锁定
     * status == 1 表示正常（未锁定），status == 0 表示被禁用（锁定）
     * 如果返回 false，Spring Security 会拒绝该用户登录
     */
    @Override
    public boolean isAccountNonLocked() { return status == 1; }

    /** 凭证（密码）是否未过期 → 始终返回 true */
    @Override
    public boolean isCredentialsNonExpired() { return true; }

    /**
     * 账号是否启用
     * 和 isAccountNonLocked 类似，status == 1 才允许登录
     */
    @Override
    public boolean isEnabled() { return status == 1; }
}
