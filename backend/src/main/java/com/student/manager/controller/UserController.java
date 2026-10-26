package com.student.manager.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.student.manager.common.Log;
import com.student.manager.common.Result;
import com.student.manager.dto.UserCreateRequest;
import com.student.manager.dto.UserUpdateRequest;
import com.student.manager.entity.SysUser;
import com.student.manager.service.SysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 用户管理控制器
 *
 * 【RESTful API 设计规范】
 * GET    /api/users      → 查询用户列表（分页）
 * GET    /api/users/{id} → 查询单个用户
 * POST   /api/users      → 新增用户
 * PUT    /api/users/{id} → 修改用户
 * DELETE /api/users/{id} → 删除用户
 *
 * 这种设计风格类似前端中的 RESTful API 调用
 * HTTP 方法表示操作类型，URL 表示资源
 *
 * 【@PreAuthorize 权限注解】
 * 在方法执行前检查当前用户是否有指定权限
 * hasAuthority('system:user:list') → 用户权限集合中必须包含 "system:user:list"
 * 如果没有权限 → 抛出 AccessDeniedException → 被 GlobalExceptionHandler 捕获 → 返回 403
 *
 * 权限标识来自数据库 sys_menu 表的 perms 字段
 * 前端登录后拿到的 permissions 集合就是这些标识
 *
 * 【@Log 操作日志注解】
 * 标注后 LogAspect 会自动记录这次操作（谁、什么时间、做了什么）
 */
@Tag(name = "用户管理")
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final SysUserService userService;

    /**
     * 查询用户列表（分页）
     *
     * 【@RequestParam】
     * 从 URL 查询参数中获取值，如 /api/users?keyword=张&page=1&pageSize=10
     * required = false → 参数可选
     * defaultValue = "1" → 默认值
     *
     * 类似前端中 const { keyword, page = 1, pageSize = 10 } = req.query
     */
    @Operation(summary = "用户列表")
    @GetMapping
    @PreAuthorize("hasAuthority('system:user:list')")
    public Result<IPage<SysUser>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        return Result.ok(userService.pageList(keyword, page, pageSize));
    }

    /**
     * 查询单个用户详情
     *
     * 【@PathVariable】
     * 从 URL 路径中获取参数，如 /api/users/123 → id = 123
     * 类似前端 Express 中的 req.params.id
     */
    @Operation(summary = "用户详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:user:query')")
    public Result<SysUser> getById(@PathVariable Long id) {
        SysUser user = userService.getById(id);
        if (user != null) user.setPassword(null);
        return Result.ok(user);
    }

    @Operation(summary = "新增用户")
    @PostMapping
    @Log(module = "用户管理", type = "新增")
    @PreAuthorize("hasAuthority('system:user:add')")
    public Result<Void> create(@Valid @RequestBody UserCreateRequest request) {
        userService.createUser(request);
        return Result.ok();
    }

    @Operation(summary = "修改用户")
    @PutMapping("/{id}")
    @Log(module = "用户管理", type = "修改")
    @PreAuthorize("hasAuthority('system:user:edit')")
    public Result<Void> update(@PathVariable Long id, @RequestBody UserUpdateRequest request) {
        userService.updateUser(id, request);
        return Result.ok();
    }

    @Operation(summary = "删除用户")
    @DeleteMapping("/{id}")
    @Log(module = "用户管理", type = "删除")
    @PreAuthorize("hasAuthority('system:user:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.ok();
    }

    @Operation(summary = "重置密码")
    @PostMapping("/{id}/reset-password")
    @Log(module = "用户管理", type = "重置密码")
    @PreAuthorize("hasAuthority('system:user:resetPwd')")
    public Result<Void> resetPassword(@PathVariable Long id) {
        userService.resetPassword(id);
        return Result.ok();
    }

    @Operation(summary = "分配角色")
    @PostMapping("/{id}/roles")
    @Log(module = "用户管理", type = "分配角色")
    @PreAuthorize("hasAuthority('system:user:assignRole')")
    public Result<Void> assignRoles(@PathVariable Long id, @RequestBody java.util.List<Long> roleIds) {
        userService.assignRoles(id, roleIds);
        return Result.ok();
    }
}
