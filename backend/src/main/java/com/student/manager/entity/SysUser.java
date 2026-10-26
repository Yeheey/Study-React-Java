package com.student.manager.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.student.manager.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统用户实体类（对应数据库 sys_user 表）
 *
 * 【实体类的作用】
 * 实体类是数据库表在 Java 中的映射，每一行数据对应一个实体对象
 * 类似前端 TypeScript 中的 interface，但实体类还可以包含业务方法
 *
 * 【@TableName("sys_user")】
 * 告诉 MyBatis-Plus 这个类对应数据库中的 sys_user 表
 * 如果不加这个注解，框架会按类名自动推断表名（SysUser → sys_user）
 *
 * 【@EqualsAndHashCode(callSuper = true)】
 * Lombok 注解：生成 equals/hashCode 时包含父类（BaseEntity）的字段
 * 否则只比较当前类自身的字段，可能导致两个 id 不同的对象被判为相等
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class SysUser extends BaseEntity {
    /** 用户名（登录账号，唯一） */
    private String username;
    /** 密码（数据库中存储的是 BCrypt 加密后的密文，永远不存明文） */
    private String password;
    /** 昵称（显示名称，可以重复） */
    private String nickname;
    /** 邮箱 */
    private String email;
    /** 手机号 */
    private String phone;
    /** 头像 URL */
    private String avatar;
    /** 状态：1=正常，0=禁用 */
    private Integer status;
}
