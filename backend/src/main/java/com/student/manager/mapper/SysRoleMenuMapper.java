package com.student.manager.mapper;

import org.apache.ibatis.annotations.*;

/**
 * 角色-菜单关联表 Mapper（操作 sys_role_menu 中间表）
 *
 * 和 SysUserRoleMapper 类似，这张表记录角色和菜单的多对多关系
 * 一个角色可以有多个菜单权限，一个菜单可以分配给多个角色
 */
@Mapper
public interface SysRoleMenuMapper {

    /** 给角色添加一个菜单权限 */
    @Insert("INSERT INTO sys_role_menu (role_id, menu_id) VALUES (#{roleId}, #{menuId})")
    void insert(@Param("roleId") Long roleId, @Param("menuId") Long menuId);

    /** 删除角色的所有菜单权限（分配菜单前先清空再重新分配） */
    @Delete("DELETE FROM sys_role_menu WHERE role_id = #{roleId}")
    void deleteByRoleId(@Param("roleId") Long roleId);
}
