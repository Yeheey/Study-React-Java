package com.student.manager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.student.manager.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 系统角色 Mapper 接口
 *
 * 继承 BaseMapper 获得基础 CRUD 方法，另外自定义了一个多表联查方法
 */
@Mapper
public interface SysRoleMapper extends BaseMapper<SysRole> {

    /**
     * 根据用户 ID 查询该用户的所有角色（多表联查）
     *
     * 【SQL 解析】
     * SELECT r.* FROM sys_role r
     * INNER JOIN sys_user_role ur ON r.id = ur.role_id  -- 关联用户角色中间表
     * WHERE ur.user_id = #{userId}                       -- 指定用户 ID
     * AND r.deleted = 0                                  -- 排除已逻辑删除的角色
     *
     * 【@Select】直接在注解中写 SQL（简单查询用注解，复杂查询用 XML 文件）
     * 【@Param】给参数命名，SQL 中用 #{userId} 引用
     *
     * 【为什么需要这个方法？】
     * RBAC 权限模型中，用户和角色是多对多关系
     * 需要通过 sys_user_role 中间表关联查询
     * 这个查询在用户登录时被 UserDetailsServiceImpl 调用
     */
    @Select("SELECT r.* FROM sys_role r INNER JOIN sys_user_role ur ON r.id = ur.role_id WHERE ur.user_id = #{userId} AND r.deleted = 0")
    List<SysRole> selectRolesByUserId(@Param("userId") Long userId);
}
