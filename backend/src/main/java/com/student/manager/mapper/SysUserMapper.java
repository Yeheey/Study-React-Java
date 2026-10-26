package com.student.manager.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.student.manager.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统用户 Mapper 接口（数据访问层 / DAO 层）
 *
 * 【Mapper 是什么？对前端开发者怎么理解？】
 * Mapper 相当于前端中的 API 请求层（如 src/api/user.ts）
 * 但区别是：前端 API 层发 HTTP 请求，后端 Mapper 层执行 SQL 语句
 *
 * 【BaseMapper<SysUser>】
 * MyBatis-Plus 提供的通用 Mapper 接口，继承后自动获得以下方法：
 *   - insert(entity)           → INSERT INTO sys_user ...
 *   - deleteById(id)           → DELETE FROM sys_user WHERE id = ?
 *   - updateById(entity)       → UPDATE sys_user SET ... WHERE id = ?
 *   - selectById(id)           → SELECT * FROM sys_user WHERE id = ?
 *   - selectList(wrapper)      → SELECT * FROM sys_user WHERE ...
 *   - selectPage(page, wrapper)→ SELECT * FROM sys_user WHERE ... LIMIT ?, ?
 *   - selectCount(wrapper)     → SELECT COUNT(*) FROM sys_user WHERE ...
 * 不需要写任何 SQL，框架根据实体类自动推断
 *
 * 【@Mapper】
 * 告诉 MyBatis 这是一个 Mapper 接口，需要生成代理实现类
 * Spring Boot 启动时会自动扫描并创建这个接口的实现
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
    // 不需要写任何方法，BaseMapper 已经提供了所有基础 CRUD 方法
    // 如果需要复杂查询（如多表联查），可以在这里添加自定义方法
}
