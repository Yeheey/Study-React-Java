package com.student.manager.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;

/**
 * MyBatis-Plus 配置类
 *
 * 【MyBatis-Plus 是什么？】
 * MyBatis-Plus 是 MyBatis 的增强工具，类似 Prisma / TypeORM 之于 Node.js
 * 提供了通用的 CRUD 方法、分页插件、自动填充等功能
 * 开发者不需要写基础的 SQL（INSERT/UPDATE/DELETE/SELECT），框架自动生成
 *
 * 【这个配置类做了两件事】
 * 1. 注册分页插件
 * 2. 配置字段自动填充（createTime、updateTime）
 */
@Configuration
public class MyBatisPlusConfig {

    /**
     * 注册 MyBatis-Plus 分页插件
     *
     * 不加这个插件，分页查询会返回所有数据（不会自动加 LIMIT 语句）
     * 加了之后，使用 Page 对象查询时会自动生成：
     *   SELECT ... FROM table LIMIT offset, size
     *
     * DbType.MYSQL 指定数据库类型为 MySQL（不同数据库的分页语法不同）
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }

    /**
     * 配置字段自动填充处理器
     *
     * 【自动填充是什么？】
     * 配合 BaseEntity 中的 @TableField(fill = FieldFill.INSERT) 注解使用
     * 在执行 INSERT 时自动设置 createTime 和 updateTime
     * 在执行 UPDATE 时自动设置 updateTime
     *
     * 好处：开发者不需要每次 save/update 时手动设置时间
     * 类似前端中的 "beforeSave" 钩子自动设置 updatedAt
     *
     * 【MetaObjectHandler】
     * MyBatis-Plus 提供的回调接口，在 insert/update 前自动执行
     */
    @Bean
    public MetaObjectHandler metaObjectHandler() {
        return new MetaObjectHandler() {
            /**
             * 插入时自动填充
             * strictInsertFill：只在字段值为 null 时才填充，不会覆盖已有值
             */
            @Override
            public void insertFill(MetaObject metaObject) {
                this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, LocalDateTime.now());
                this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
            }

            /**
             * 更新时自动填充
             * strictUpdateFill：只在字段值为 null 时才填充
             */
            @Override
            public void updateFill(MetaObject metaObject) {
                this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
            }
        };
    }
}
