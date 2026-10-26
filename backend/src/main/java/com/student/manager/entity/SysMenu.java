package com.student.manager.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.student.manager.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 系统菜单实体类（对应数据库 sys_menu 表）
 *
 * 【菜单的三种类型】
 * menuType 字段区分：
 *   0 = 目录（一级菜单，如"系统管理"）
 *   1 = 菜单（页面，如"用户管理"页面）
 *   2 = 按钮（操作权限，如"新增用户"按钮，对应前端的权限标识）
 *
 * 【树形结构】
 * 菜单通过 parentId 形成父子关系，类似前端的树形数据结构
 * parentId = 0 或 null 表示顶级菜单
 * 最终返回给前端时会组装成树形 JSON，前端用 Ant Design 的 Tree 组件渲染
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_menu")
public class SysMenu extends BaseEntity {
    /** 父菜单 ID（0 或 null 表示顶级菜单） */
    private Long parentId;
    /** 菜单名称，如 "用户管理"、"新增用户" */
    private String menuName;
    /** 菜单类型：0=目录，1=菜单，2=按钮 */
    private Integer menuType;
    /** 菜单图标（前端使用 Ant Design 图标名） */
    private String icon;
    /** 路由路径（前端路由，如 "/system/user"） */
    private String path;
    /** 权限标识（如 "system:user:list"），用于 @PreAuthorize 注解做按钮级权限控制 */
    private String perms;
    /** 排序号 */
    private Integer sort;
    /** 是否可见：0=显示，1=隐藏 */
    private Integer visible;

    /**
     * 子菜单列表（用于构建树形结构）
     * exist = false 表示不映射到数据库，仅在内存中组装树形数据时使用
     */
    @TableField(exist = false)
    private List<SysMenu> children;
}
