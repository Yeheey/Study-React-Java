package com.student.manager.common;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 实体基类（类似前端 TypeScript 中的 BaseInterface / 泛型基类）
 *
 * 所有数据库表对应的实体类都继承这个类，自动拥有以下通用字段：
 *   - id：主键
 *   - createTime：创建时间
 *   - updateTime：更新时间
 *   - deleted：逻辑删除标记
 *
 * 【abstract 关键字】
 * 抽象类不能被实例化，只能被继承。类似前端的 abstract class
 *
 * 【MyBatis-Plus 注解说明】
 * 这些注解告诉 MyBatis-Plus 框架如何处理字段与数据库列的映射关系
 */
@Data
public abstract class BaseEntity {
    /**
     * 主键 ID
     * @TableId：标记为主键字段
     * IdType.AUTO：数据库自增（类似前端数据库的自增 ID）
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 创建时间
     * @TableField(fill = FieldFill.INSERT)：在插入数据时自动填充
     * 具体填充逻辑在 MyBatisPlusConfig 的 MetaObjectHandler 中定义
     * 开发者不需要手动 setCreateTime()，框架会自动设置
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     * FieldFill.INSERT_UPDATE：在插入和更新时都会自动填充
     * 每次修改数据时自动更新这个时间戳
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 逻辑删除标记（0=未删除，1=已删除）
     *
     * 【什么是逻辑删除？】
     * 数据不是真正从数据库中 DELETE，而是把 deleted 字段标记为 1
     * 查询时 MyBatis-Plus 会自动加上 WHERE deleted = 0 条件
     * 好处：数据可以恢复，且保留了操作记录
     *
     * @TableLogic：告诉 MyBatis-Plus 这是逻辑删除字段
     *   - removeById() 实际执行 UPDATE SET deleted=1 而不是 DELETE
     *   - select 查询自动过滤 deleted=1 的记录
     */
    @TableLogic
    private Integer deleted;
}
