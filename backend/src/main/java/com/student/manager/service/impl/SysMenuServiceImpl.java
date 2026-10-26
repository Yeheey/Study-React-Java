package com.student.manager.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.student.manager.entity.SysMenu;
import com.student.manager.mapper.SysMenuMapper;
import com.student.manager.service.SysMenuService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 系统菜单服务实现类
 *
 * 【树形结构构建算法】
 * 前端 Ant Design 的 Tree/Menu 组件需要树形数据：
 * [{ id: 1, children: [{ id: 3 }, { id: 4 }] }, { id: 2 }]
 *
 * 数据库中存的是平铺数据（每条记录有 parentId）：
 * | id | parent_id | name   |
 * | 1  | 0         | 系统管理 |
 * | 2  | 0         | 学生管理 |
 * | 3  | 1         | 用户管理 |
 * | 4  | 1         | 角色管理 |
 *
 * buildMenuTree 方法把平铺数据转成树形结构，类似前端的：
 *   const buildTree = (list) => list.filter(item => !item.parentId)
 *     .map(item => ({ ...item, children: list.filter(c => c.parentId === item.id) }))
 */
@Service
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenu> implements SysMenuService {

    @Override
    public List<SysMenu> listAll(String keyword) {
        LambdaQueryWrapper<SysMenu> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(SysMenu::getMenuName, keyword);
        }
        wrapper.orderByAsc(SysMenu::getSort);
        List<SysMenu> menus = list(wrapper);
        return buildMenuTree(menus);
    }

    /**
     * 将平铺的菜单列表组装成树形结构
     *
     * 【算法步骤】
     * 1. 按 parentId 分组 → Map<parentId, List<menu>>
     * 2. 找到所有 parentId=0 的菜单作为根节点
     * 3. 递归为每个根节点挂载子节点
     *
     * 时间复杂度 O(n)，比嵌套循环的 O(n²) 更高效
     */
    @Override
    public List<SysMenu> buildMenuTree(List<SysMenu> menus) {
        // 第一步：按 parentId 分组（类似 lodash 的 _.groupBy(menus, 'parentId')）
        Map<Long, List<SysMenu>> menuMap = menus.stream()
                .collect(Collectors.groupingBy(m -> m.getParentId() != null ? m.getParentId() : 0L));

        // 第二步：找到所有根节点（parentId=0 或 null）
        List<SysMenu> roots = menuMap.getOrDefault(0L, new ArrayList<>());
        // 第三步：递归构建子树
        for (SysMenu root : roots) {
            buildChildren(root, menuMap);
        }
        return roots;
    }

    /**
     * 递归构建子节点
     * 类似前端的递归渲染树形组件
     */
    private void buildChildren(SysMenu parent, Map<Long, List<SysMenu>> menuMap) {
        List<SysMenu> children = menuMap.getOrDefault(parent.getId(), new ArrayList<>());
        parent.setChildren(children);
        // 递归处理每个子节点的子节点
        for (SysMenu child : children) {
            buildChildren(child, menuMap);
        }
    }

    @Override
    public void createMenu(SysMenu menu) {
        save(menu);
    }

    @Override
    public void updateMenu(Long id, SysMenu menu) {
        menu.setId(id);
        updateById(menu);
    }

    @Override
    public void deleteMenu(Long id) {
        removeById(id);
    }
}
