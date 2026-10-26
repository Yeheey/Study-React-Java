package com.student.manager.mapper;

import org.apache.ibatis.annotations.*;

/**
 * 用户-角色关联表 Mapper（操作 sys_user_role 中间表）
 *
 * 【为什么没有继承 BaseMapper？】
 * 因为 sys_user_role 是一张纯关联表，只有 user_id 和 role_id 两个字段
 * 没有对应的实体类，所以不能用 BaseMapper
 * 需要手动写 SQL 来操作这张表
 *
 * 【这张表的作用】
 * 实现用户和角色的多对多关系：
 *   一个用户可以有多个角色（如张三既是"管理员"又是"审计员"）
 *   一个角色可以分配给多个用户
 * 中间表记录所有的 (user_id, role_id) 配对
 */
@Mapper
public interface SysUserRoleMapper {

    /** 给用户添加一个角色（插入一条关联记录） */
    @Insert("INSERT INTO sys_user_role (user_id, role_id) VALUES (#{userId}, #{roleId})")
    void insert(@Param("userId") Long userId, @Param("roleId") Long roleId);

    /** 删除用户的所有角色（分配角色前先清空再重新分配） */
    @Delete("DELETE FROM sys_user_role WHERE user_id = #{userId}")
    void deleteByUserId(@Param("userId") Long userId);

    /** 删除用户的指定角色 */
    @Delete("DELETE FROM sys_user_role WHERE user_id = #{userId} AND role_id = #{roleId}")
    void delete(@Param("userId") Long userId, @Param("roleId") Long roleId);

    /** 查询用户的所有角色 ID（用于回显已分配的角色） */
    @Select("SELECT role_id FROM sys_user_role WHERE user_id = #{userId}")
    java.util.List<Long> selectRoleIdsByUserId(@Param("userId") Long userId);
}
