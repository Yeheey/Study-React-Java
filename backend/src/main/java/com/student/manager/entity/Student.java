package com.student.manager.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.student.manager.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 学生实体类（对应数据库 student 表）
 * 这是系统的核心业务实体，代表学生管理模块的主要数据模型
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("student")
public class Student extends BaseEntity {
    /** 学号（唯一标识） */
    private String studentNo;
    /** 姓名 */
    private String name;
    /** 性别 */
    private String gender;
    /** 年龄 */
    private Integer age;
    /** 班级 */
    private String className;
    /** 专业 */
    private String major;
    /** 手机号 */
    private String phone;
    /** 邮箱 */
    private String email;
    /** 地址 */
    private String address;
    /** 头像 URL */
    private String avatar;
    /** 状态 */
    private String status;
}
