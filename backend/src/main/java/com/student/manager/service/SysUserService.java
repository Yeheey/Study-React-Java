package com.student.manager.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.student.manager.dto.UserCreateRequest;
import com.student.manager.dto.UserUpdateRequest;
import com.student.manager.entity.SysUser;

/**
 * 系统用户服务接口
 *
 * 【IPage<SysUser>】
 * MyBatis-Plus 的分页结果封装对象，包含：
 *   - records：当前页的数据列表
 *   - total：总记录数
 *   - pages：总页数
 *   - current：当前页码
 *   - size：每页大小
 * 前端拿到后可以直接渲染分页组件
 */
public interface SysUserService extends IService<SysUser> {
    /** 分页查询用户列表（支持关键字搜索） */
    IPage<SysUser> pageList(String keyword, int page, int pageSize);
    /** 创建用户 */
    void createUser(UserCreateRequest request);
    /** 更新用户 */
    void updateUser(Long id, UserUpdateRequest request);
    /** 删除用户（同时清除角色关联） */
    void deleteUser(Long id);
    /** 重置密码为默认值 "123456" */
    void resetPassword(Long id);
    /** 给用户分配角色 */
    void assignRoles(Long userId, java.util.List<Long> roleIds);
}
