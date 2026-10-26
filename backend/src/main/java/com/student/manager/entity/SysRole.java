package com.student.manager.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.student.manager.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 系统角色实体类（对应数据库 sys_role 表）
 *
 * 【RBAC 权限模型中的角色】
 * 用户(User) ←多对多→ 角色(Role) ←多对多→ 菜单/权限(Menu)
 * 一个用户可以有多个角色，一个角色可以分配给多个用户
 * 角色和菜单之间也是多对多关系
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_role")
public class SysRole extends BaseEntity {
    /** 角色名称，如 "管理员"、"普通用户" */
    private String roleName;
    /** 角色标识（唯一编码），如 "admin"、"user"，用于代码中判断角色 */
    private String roleKey;
    /** 排序号，数字越小越靠前 */
    private Integer sort;
    /** 状态：1=正常，0=禁用 */
    private Integer status;
    /** 备注 */
    private String remark;

    /**
     * 该角色关联的菜单 ID 列表
     *
     * 【@TableField(exist = false)】
     * 表示这个字段在数据库表中不存在，不会映射到数据库列
     * 它只用于前端传参和后端处理时的临时数据承载
     * 类似前端中 interface 的可选属性，只在特定场景下使用
     */
    @TableField(exist = false)
    private List<Long> menuIds;
}
