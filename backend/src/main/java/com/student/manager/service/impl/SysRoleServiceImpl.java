package com.student.manager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.student.manager.entity.SysRole;
import com.student.manager.mapper.SysRoleMapper;
import com.student.manager.mapper.SysRoleMenuMapper;
import com.student.manager.service.SysRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 系统角色服务实现类
 */
@Service
@RequiredArgsConstructor
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {

    /** 角色-菜单关联表 Mapper */
    private final SysRoleMenuMapper roleMenuMapper;

    @Override
    public IPage<SysRole> pageList(String keyword, int page, int pageSize) {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(SysRole::getRoleName, keyword);
        }
        // 按排序号升序
        wrapper.orderByAsc(SysRole::getSort);
        return page(new Page<>(page, pageSize), wrapper);
    }

    @Override
    public void createRole(SysRole role) {
        save(role);
    }

    @Override
    public void updateRole(Long id, SysRole role) {
        role.setId(id);
        updateById(role);
    }

    /**
     * 删除角色
     * 同时清除该角色在 sys_role_menu 中的菜单权限关联
     */
    @Override
    @Transactional
    public void deleteRole(Long id) {
        removeById(id);
        roleMenuMapper.deleteByRoleId(id);
    }

    /**
     * 给角色分配菜单权限
     * 和用户分配角色的逻辑一样：先删后增
     */
    @Override
    @Transactional
    public void assignMenus(Long roleId, List<Long> menuIds) {
        roleMenuMapper.deleteByRoleId(roleId);
        if (menuIds != null) {
            for (Long menuId : menuIds) {
                roleMenuMapper.insert(roleId, menuId);
            }
        }
    }
}
