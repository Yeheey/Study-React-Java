package com.student.manager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.student.manager.entity.SysMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 系统菜单 Mapper 接口
 */
@Mapper
public interface SysMenuMapper extends BaseMapper<SysMenu> {

    /**
     * 根据角色 ID 查询该角色拥有的所有菜单
     *
     * 【SQL 解析】
     * 通过 sys_role_menu 中间表关联查询角色和菜单的关系
     * ORDER BY m.sort 按排序号升序排列
     *
     * 这个方法在 UserDetailsServiceImpl 中被调用：
     * 用户登录时 → 查出所有角色 → 对每个角色查出菜单 → 汇总所有权限标识
     */
    @Select("SELECT m.* FROM sys_menu m INNER JOIN sys_role_menu rm ON m.id = rm.menu_id WHERE rm.role_id = #{roleId} AND m.deleted = 0 ORDER BY m.sort")
    List<SysMenu> selectMenusByRoleId(@Param("roleId") Long roleId);
}
