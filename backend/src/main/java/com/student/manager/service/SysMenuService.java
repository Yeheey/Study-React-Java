package com.student.manager.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.student.manager.entity.SysMenu;

import java.util.List;

/**
 * 系统菜单服务接口
 */
public interface SysMenuService extends IService<SysMenu> {
    /** 查询所有菜单（返回树形结构） */
    List<SysMenu> listAll(String keyword);
    /** 将平铺的菜单列表组装成树形结构 */
    List<SysMenu> buildMenuTree(List<SysMenu> menus);
    /** 创建菜单 */
    void createMenu(SysMenu menu);
    /** 更新菜单 */
    void updateMenu(Long id, SysMenu menu);
    /** 删除菜单 */
    void deleteMenu(Long id);
}
