package com.student.manager.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.student.manager.entity.SysRole;

import java.util.List;

/**
 * 系统角色服务接口
 */
public interface SysRoleService extends IService<SysRole> {
    /** 分页查询角色列表 */
    IPage<SysRole> pageList(String keyword, int page, int pageSize);
    /** 创建角色 */
    void createRole(SysRole role);
    /** 更新角色 */
    void updateRole(Long id, SysRole role);
    /** 删除角色（同时清除菜单权限关联） */
    void deleteRole(Long id);
    /** 给角色分配菜单权限 */
    void assignMenus(Long roleId, List<Long> menuIds);
}
