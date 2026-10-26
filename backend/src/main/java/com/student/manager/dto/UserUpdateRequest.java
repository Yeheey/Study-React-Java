package com.student.manager.dto;

import lombok.Data;

/**
 * 更新用户请求 DTO
 * 和 UserCreateRequest 的区别：
 *   - 不包含 username（用户名创建后不可修改）
 *   - 不包含 password（密码修改走单独的 resetPassword 接口）
 *   - 所有字段都是可选的，只更新传入的字段
 */
@Data
public class UserUpdateRequest {
    private String nickname;
    private String email;
    private String phone;
    private Integer status;
}
