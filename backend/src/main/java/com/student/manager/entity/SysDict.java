package com.student.manager.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.student.manager.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 数据字典实体类（对应数据库 sys_dict 表）
 *
 * 【什么是数据字典？】
 * 数据字典用来管理系统中的固定选项/枚举值，类似前端中的 const options = [...]
 * 例如：性别（男/女）、状态（启用/禁用）、学历（本科/硕士/博士）等
 *
 * 好处：前端下拉框的选项可以从后端接口动态获取，修改选项不需要改前端代码
 *
 * 【字段说明】
 * dictType 是字典分类标识，如 "sys_gender" 表示性别字典
 * dictValue 是实际存储的值，如 "1"
 * dictName 是显示名称，如 "男"
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_dict")
public class SysDict extends BaseEntity {
    /** 字典名称（显示值），如 "男" */
    private String dictName;
    /** 字典类型（分类标识），如 "sys_gender" */
    private String dictType;
    /** 字典值（存储值），如 "1" */
    private String dictValue;
    /** 排序号 */
    private Integer sort;
    /** 状态：1=正常，0=禁用 */
    private Integer status;
    /** 备注 */
    private String remark;
}
