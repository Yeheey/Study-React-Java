package com.student.manager.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 创建用户请求 DTO
 * 前端新增用户时传入的参数，和 SysUser 实体相比：
 *   - 不包含 id（由数据库自增生成）
 *   - 不包含 avatar（新建时默认为空）
 *   - password 是必填的（新建用户必须设置密码）
 */
@Data
public class UserCreateRequest {
    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;

    /** 昵称（可选） */
    private String nickname;
    /** 邮箱（可选） */
    private String email;
    /** 手机号（可选） */
    private String phone;
    /** 状态：1=正常，0=禁用（可选，默认 1） */
    private Integer status;
}
